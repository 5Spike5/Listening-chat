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
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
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
            String userId = stompPrincipal.getName();
            if (userId != null){
                System.out.println("User Connected: "  + " (ID: " + userId + ") Session: " + headerAccessor.getSessionId() + " (from Principal)");
                onlineUsers.put(Long.valueOf(userId),headerAccessor.getSessionId());//记录用户上线状态
                //广播某一用户上线消息
                Map<String,Object> onlineMessage = new HashMap<>();
                onlineMessage.put("userId",Long.valueOf(userId));
                onlineMessage.put("isOnline",true);
                onlineMessage.put("type","USER_ONLINE");
                messagingTemplate.convertAndSend("/topic/userStatus",onlineMessage);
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
            String userId = stompPrincipal.getName();

            if (userId != null) {
                System.out.println("User Disconnected: " + " (ID: " + userId + ")");
                onlineUsers.remove(Long.valueOf(userId)); // 移除用户下线状态
                // 简单广播下线消息
                Map<String, Object> message = new HashMap<>();
                message.put("userId", Long.valueOf(userId));
                message.put("isOnline", false);
                message.put("type", "USER_OFFLINE");
                messagingTemplate.convertAndSend("/topic/userStatus", message);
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
    // 获取在线用户列表（简单返回ID集合）
    public static Set<Long> getOnlineUserIds(){
        return onlineUsers.keySet();
    }
}
