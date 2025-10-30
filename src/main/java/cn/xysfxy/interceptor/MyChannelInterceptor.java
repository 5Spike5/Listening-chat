package cn.xysfxy.interceptor;

import cn.xysfxy.principal.SimpleStompPrincipal;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class MyChannelInterceptor implements ChannelInterceptor {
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
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // 1. 从底层 WebSocket 会话属性中获取 HandshakeInterceptor 设置的认证信息
            // 注意：这里的 sessionAttributes 是由 Spring 从底层 WebSocket Session 桥接过来的
            // 如果 HandshakeInterceptor 成功设置，这里就能拿到
            Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

            if (sessionAttributes != null) {
                String userId = (String) sessionAttributes.get("userId");
                String username = (String) sessionAttributes.get("username");

                if (userId != null && username != null) {
                    // 2. 创建一个 Principal 对象
                    SimpleStompPrincipal principal = new SimpleStompPrincipal( userId);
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
}
