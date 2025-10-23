package cn.xysfxy.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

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
        Map<String,Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if (sessionAttributes != null) {
            Long userId = (Long) sessionAttributes.get("userId");
            String username = (String) sessionAttributes.get("username");
            //String nickname = (String) sessionAttributes.get("nickname");

            if (userId != null){
                System.out.println("User Connected: " + username + " (ID: " + userId + ") Session: " + headerAccessor.getSessionId());
                onlineUsers.put(userId,headerAccessor.getSessionId());//记录用户上线状态

                // 广播用户上线消息 (可选)
//                ChatMessage connectMessage = new ChatMessage();
//                connectMessage.setType(ChatMessage.TYPE_CONNECT);
//                connectMessage.setSenderId(userId);
//                connectMessage.setSenderUsername(username);
//                connectMessage.setSenderNickname(nickname);
//                connectMessage.setContent((nickname != null ? nickname : username) + " 上线了！");
//                connectMessage.setTimestamp(LocalDateTime.now());
//                messagingTemplate.convertAndSend("/topic/public", connectMessage); // 广播给所有在线用户
            }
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
        Map<String,Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if (sessionAttributes != null){
            Long userId = (Long) sessionAttributes.get("userId");
            String username = (String) sessionAttributes.get("username");
            //String nickname = (String) sessionAttributes.get("nickname");

            if (userId != null) {
                System.out.println("User Disconnected: " + username + " (ID: " + userId + ")");
                onlineUsers.remove(userId); // 移除用户下线状态

                // 广播用户下线消息 (可选)
//                ChatMessage disconnectMessage = new ChatMessage();
//                disconnectMessage.setType(ChatMessage.TYPE_LEAVE);
//                disconnectMessage.setSenderId(userId);
//                disconnectMessage.setSenderUsername(username);
//                disconnectMessage.setSenderNickname(nickname);
//                disconnectMessage.setContent((nickname != null ? nickname : username) + " 下线了。");
//                disconnectMessage.setTimestamp(LocalDateTime.now());
//                messagingTemplate.convertAndSend("/topic/public", disconnectMessage); // 广播给所有在线用户
            }
        }
    }

    public static boolean isUserOnline(Long userId){
        return onlineUsers.containsKey(userId);
    }
}
