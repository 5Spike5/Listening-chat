package cn.xysfxy.interceptor;

import cn.xysfxy.principal.SimpleStompPrincipal;
import cn.xysfxy.services.UserService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.Cookie;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;


/**
 * WebSocket握手拦截器，用于在建立WebSocket连接时进行用户认证和信息传递。
 * 使用 JWT Token 和 Redis 进行认证。
 */
@Component
public class WebSocketAuthHandshakeInterceptor implements HandshakeInterceptor {

    private final UserService userService;
    private final StringRedisTemplate redisTemplate;

    @Autowired
    public WebSocketAuthHandshakeInterceptor(UserService userService, StringRedisTemplate redisTemplate) {
        this.userService = userService;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 在WebSocket握手之前执行认证。
     * 客户端可以通过HTTP Header `Authorization` 或 URL参数 `token` 传递JWT。
     * @param request ServerHttpRequest
     * @param response ServerHttpResponse
     * @param wsHandler WebSocketHandler
     * @param attributes Map<String, Object>
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        System.out.println("--- WebSocket Handshake: Before");
        System.out.println("Request URL: "+request.getURI());

        String token = null;

        // 1. 尝试从 Authorization header 中获取 Token
        // 推荐方式：客户端在建立SockJS连接时，通过SockJS的`headers`选项传递
        // 例如：new SockJS('/ws-im', null, {headers: {'Authorization': 'Bearer ' + jwtToken}});
        HttpHeaders headers = request.getHeaders();
        String authorizationHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
        System.out.println("WebSocket Handshake Authorization Header: " + authorizationHeader);
        if (StringUtils.isNotBlank(authorizationHeader) && authorizationHeader.startsWith("Bearer ")){
            token = authorizationHeader.substring(7);// "Bearer ".length()
        }
        //2.尝试从cookie获取token
        if (request instanceof ServletServerHttpRequest servletRequest){
            Cookie[] cookies = servletRequest.getServletRequest().getCookies();
            if (cookies != null){
                for (Cookie cookie : cookies){
                    if ("AUTH_TOKEN".equals(cookie.getName())){
                        token=cookie.getValue();
//                        System.out.println("WebSocket Handshake Token from Cookie: " + token);
                        break;
                    }
                }
            }
        }

        //3. 如果头部没有找到，尝试从查询参数获取 (用于SockJS回退)
        if (token == null) {
            URI uri = request.getURI();
            MultiValueMap<String, String> queryParams = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
            token = queryParams.getFirst("token");
            System.out.println("WebSocket Handshake Token from Query Param: " + token);
        }

        if (StringUtils.isBlank(token)){
            System.err.println("Authentication failed: No JWT Token provided.");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return  false;
        }

        // --- JWT Token 验证和解析 ---
        try {
            // 1. 从 Redis 中验证 Token 是否有效 (未失效或被登出)
            ValueOperations<String, String> operations = redisTemplate.opsForValue();
            String redisToken = operations.get(token);// LoginInterceptor也是用整个token作为key
            if (redisToken == null){
                System.err.println("Authentication failed: Token not found in Redis (expired or logged out).");
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return  false;
            }

            // 2. 解码 Token 获取用户信息
            // 注意：这里我们使用JWT.decode(redisToken)而不是token，因为redisToken可能包含额外信息，
            // 但如果你的redisTemplate存储的是原始token，则直接使用JWT.decode(token)
            // 你的LoginInterceptor用的是JWT.decode(redisToken)，所以这里保持一致
            DecodedJWT decodedJWT = JWT.decode(redisToken);
            Long userId = decodedJWT.getClaim("id").asLong();
            String username = decodedJWT.getClaim("username").asString();

            if (userId == null || StringUtils.isBlank(username)){
                System.err.println("Authentication failed: Invalid JWT claims (id or username missing).");
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return  false;
            }

            // 3. 将用户信息存储到 WebSocket 会话属性中
            // 这些属性可以在后续的 WebSocketEventListener 和 @MessageMapping 方法中获取
            attributes.put("userId",userId);
            attributes.put("username",username);

            // TODO: 如果需要用户昵称和头像，可以在这里从数据库查询并放入attributes
            // Optional<User> userOptional = userService.findById(userId);
            // if (userOptional.isPresent()) {
            //     User user = userOptional.get();
            //     attributes.put("nickname", user.getNickname());
            //     attributes.put("avatarUrl", user.getAvatarUrl());
            // } else {
            //     // 用户ID在JWT中有效但在数据库中不存在，可能数据不一致
            //     System.err.println("Authentication failed: User ID " + userId + " from JWT not found in DB.");
            //     response.setStatusCode(HttpStatus.UNAUTHORIZED);
            //     return false;
            // }
            System.out.println("User " + username + " (ID: " + userId + ") successfully authenticated for WebSocket.");
            System.out.println("Handshake Attributes before return: " + attributes);
            return true; // 认证成功，允许握手
        }catch (Exception e){
            System.err.println("Authentication failed: JWT Token processing error: " + e.getMessage());
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    /**
     * 在握手之后执行，无论成功或者失败
     * @param request ServerHttpRequest
     * @param response ServerHttpResponse
     * @param wsHandler WebSocketHandler
     * @param exception Exception
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null){
            System.err.println("WebSocket Handshake after. Exception: " + exception.getMessage());
        }
        System.out.println("--- WebSocket Handshake: After ---");
    }
}
