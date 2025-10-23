package cn.xysfxy.config;

import cn.xysfxy.interceptor.WebSocketAuthHandshakeInterceptor;
import cn.xysfxy.principal.SimpleStompPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.Map;


/**
 * WebSocket配置类
 * 启用WebSocket消息代理，配置消息路由和端点。
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    //建立握手之前，蓝机器介入，处理用户的认证信息
    private final WebSocketAuthHandshakeInterceptor handshakeInterceptor;

    @Autowired
    public WebSocketConfig(WebSocketAuthHandshakeInterceptor handshakeInterceptor) {
        this.handshakeInterceptor = handshakeInterceptor;
    }


    /** 配置消息代理 (Message Broker)。
     *  消息代理负责将消息从一个客户端路由到另一个客户端或多个客户端。
     * @param config MessageBrokerRegistry
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
//        config.setPathMatcher(new AntPathMatcher("."));

        // 1. 配置 Simple Broker，是Spring WebSocket提供的一个内存消息代理，简单高效。
        // 这些前缀的消息会直接发送到订阅的客户端 (STOMP 协议中的 PUBLISH/SUBSCRIBE 模式)。
        // "/topic": 通常用于广播消息，例如：群聊、系统通知。
        // "/queue": 通常用于点对点消息，每个用户有自己的私有队列，但Spring的`@SendToUser`会通过`/user`前缀自动处理。
        config.enableSimpleBroker("/topic","/queue");

        // 2. 配置应用目的地前缀 (Application Destination Prefixes)
        // 客户端发送到服务器的消息，如果目的地以 "/app" 开头，会被路由到带有 @MessageMapping 注解的方法。
        // 例如：客户端发送到 "/app/chat.private" 会被路由到相应的控制器方法。
        config.setApplicationDestinationPrefixes("/app");

        // 3. 配置用户目的地前缀 (User Destination Prefix)
        // 这是实现一对一聊天的关键。当发送消息到 "/user/{username}/queue/messages" 时，
        // Spring 会自动找到名为 "{username}" 的用户的所有 WebSocket 会话，并将消息发送给他。
        // 对于你仿微信的项目，这个功能至关重要，用于私聊消息。
        config.setUserDestinationPrefix("/user");

        // TODO: 如果未来需要更复杂的代理，例如支持外部消息队列 (RabbitMQ, Kafka)，
        // 可以配置 `config.setApplicationDestinationPrefixes` 和 `config.enableStompBrokerRelay`
        // config.enableStompBrokerRelay("/topic", "/queue")
        //       .setRelayHost("localhost")
        //       .setRelayPort(61613) // 例如 ActiveMQ 默认STOMP端口
        //       .setClientLogin("guest")
        //       .setClientPasscode("guest");
    }


    /**
     * .addInterceptors(handshakeInterceptor): 在这里注册了我们的 WebSocketAuthHandshakeInterceptor。任何尝试连接 /ws-im 的客户端都必须先通过这个拦截器。
     * @param registry StompEndpointRegistry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册一个STOMP端点，客户端将使用它来连接到WebSocket服务器。
        // 例如：ws://localhost:8080/ws-im
        // `addInterceptors(handshakeInterceptor)`: 添加我们自定义的握手拦截器，用于在连接建立时进行用户认证和信息传递。
        // `withSockJS()`: 启用SockJS回退选项。如果浏览器不支持WebSocket，SockJS会使用HTTP长轮询等方式模拟WebSocket连接，
        // 提高了兼容性，这对于老旧浏览器或网络环境不稳定的客户端非常有用。
        registry.addEndpoint("/ws-im")//这是客户端连接WebSocket的URL路径。例如，前端会连接 ws://localhost:8080/ws-im
                .addInterceptors(handshakeInterceptor)//注入用户认证拦截器
                .setAllowedOriginPatterns("*");//允许所有来源进行拦截，生产环境限制为特定域名,在生产环境中，这应该被限制为你的前端域名，以防止跨站
//                .withSockJS();

        // 也可以注册其他端点，例如，用于特定功能的WebSocket连接
        // registry.addEndpoint("/ws-admin").withSockJS();
    }


    /**
     * 配置客户端入站通道拦截器
     * 这是解决 HandshakeInterceptor 属性无法传递到 SessionConnectedEvent 的关键
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            /**
             * 在消息发送前执行拦截
             * @param message 消息
             * @param channel 消息通道
             * @return 经过处理的消息
             */
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                // 获取消息的 StompHeaderAccessor，用于访问 STOMP 消息头信息
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                // 只处理 STOMP CONNECT 命令，因为这是用户连接时的第一个 STOMP 消息
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    // 1. 从底层 WebSocket 会话属性中获取 HandshakeInterceptor 设置的认证信息
                    // 注意：这里的 sessionAttributes 是由 Spring 从底层 WebSocket Session 桥接过来的
                    // 如果 HandshakeInterceptor 成功设置，这里就能拿到
                    Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

                    if (sessionAttributes != null) {
                        Long userId = (Long) sessionAttributes.get("userId");
                        String username = (String) sessionAttributes.get("username");

                        if (userId != null && username != null) {
                            // 2. 创建一个 Principal 对象
                            SimpleStompPrincipal principal = new SimpleStompPrincipal(username, userId);
                            // 3. 将 Principal 对象设置到 StompHeaderAccessor 中
                            // Spring 会通过这个 Principal 对象来管理用户的会话和认证信息
                            accessor.setUser(principal); // 这一行是核心
                            System.out.println("ChannelInterceptor: CONNECT command processed. User '" + username + "' (ID: " + userId + ") set as Principal.");
                        } else {
                            System.err.println("ChannelInterceptor: userId or username not found in session attributes during CONNECT.");
                        }
                    } else {
                        System.err.println("ChannelInterceptor: Session attributes are null during STOMP CONNECT command. This might indicate an issue with HandshakeInterceptor's attribute propagation.");
                    }
                }
                return message; // 必须返回消息，否则消息不会继续处理
            }
            // 你也可以实现 postSend, afterSendCompletion 等方法进行其他处理
        });
    }
}
