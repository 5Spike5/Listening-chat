package cn.xysfxy.event;

import cn.xysfxy.principal.SimpleStompPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket事件监听器，用于监听用户连接和断开事件，管理用户在线状态。
 */
@Component
@EnableWebSocketMessageBroker
public class WebEventListener {
    private final SimpMessageSendingOperations messagingTemplate;
    private static final Map<Long,String> onlineUsers = new ConcurrentHashMap<>();//存储 UserId -> SessionId

    @Autowired
    public WebEventListener(SimpMessageSendingOperations messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * 监听SessionConnectedEvent (用户连接事件)。
     * 当用户成功建立WebSocket连接后触发。
     *
     * @param event SessionConnectedEvent
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal principal = headerAccessor.getUser();
        if (principal instanceof SimpleStompPrincipal stompPrincipal){
            Long userId = stompPrincipal.getUserId();
            String username = stompPrincipal.getName();
            if (userId != null){
                System.out.println("User Connected: " + username + " (ID: " + userId + ") Session: " + headerAccessor.getSessionId() + " (from Principal)");
                onlineUsers.put(userId,headerAccessor.getSessionId());//记录用户上线状态
            } else {
                System.err.println("User ID not found in Principal for connected user.");
            }
        }else {
            // 如果 Principal 为 null 或不是我们的类型，打印错误信息
            System.err.println("Principal is null or not SimpleStompPrincipal in SessionConnectedEvent. Principal: " + principal);
            System.err.println("Session attributes were also likely null, check WebSocketConfig's ChannelInterceptor.");
        }
    }


    /**
     * 监听SessionDisconnectEvent (用户断开连接事件)。
     * 当用户断开WebSocket连接后触发。
     *
     * @param event SessionDisconnectEvent
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event){
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        // !!! 同样从 Principal 获取用户信息 !!!
        Principal principal = headerAccessor.getUser();

        if (principal instanceof SimpleStompPrincipal stompPrincipal) {
            Long userId = stompPrincipal.getUserId();
            String username = stompPrincipal.getName();

            if (userId != null) {
                System.out.println("User Disconnected: " + username + " (ID: " + userId + ")");
                onlineUsers.remove(userId); // 移除用户下线状态
            } else {
                System.err.println("User ID not found in Principal for disconnected user.");
            }
        } else {
            System.err.println("Principal is null or not SimpleStompPrincipal in SessionDisconnectEvent. Principal: " + principal);
        }
    }

    public static boolean isUserOnline(Long userId){
        return onlineUsers.containsKey(userId);
    }
}
