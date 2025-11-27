package cn.xysfxy.interceptor;

import cn.xysfxy.utils.ThreadLocalUtils;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 添加请求信息日志
        System.out.println("=== LoginInterceptor Debug ===");
        System.out.println("Request URL: " + request.getRequestURL());
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Method: " + request.getMethod());

        // 打印所有请求头
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            System.out.println(headerName + ": " + request.getHeader(headerName));
        }
        //令牌验证
        String authorizationHeader = request.getHeader("Authorization");

        // ！！！重要修改：处理 Authorization 头可能为 null 的情况 ！！！
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            System.err.println("LoginInterceptor: Missing or invalid Authorization header.");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
            return false;
        }
        String token = authorizationHeader.substring(7);
        try {
            //从redis获取token和此刻获取的token比对，如果相同则放行
            ValueOperations<String, String> operations = redisTemplate.opsForValue();
            String redisToken = operations.get(token);
            if (redisToken == null){
                //token已经失效
                throw new RuntimeException();
            }
            //token没有失效，redis中还有,解码token获取用户id和username
            DecodedJWT decode = JWT.decode(redisToken);
            Map<String,Object> data = new HashMap<>(Map.of(
                    "id",decode.getClaim("id").asString(),
                    "username", decode.getClaim("username").asString()));
            //把data业务存进ThreadLocal中
            ThreadLocalUtils.set(data);
            //放行
            return true;
        }catch (Exception e){
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtils.remove();
    }
}
