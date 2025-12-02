package cn.xysfxy.controller;

import cn.xysfxy.entity.GroupMessage;
import cn.xysfxy.entity.PrivateMessage;
import cn.xysfxy.entity.User;
import cn.xysfxy.entity.VO.GroupMessageVO;
import cn.xysfxy.event.WebEventListener;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.GroupMessageService;
import cn.xysfxy.services.OfflineMessageService;
import cn.xysfxy.services.PrivateMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 统一管理 WebSocket 消息收发
 * 负责点对点消息、群聊消息、离线推送
 */
@Slf4j
@Controller
public class WebSocketController {
    @Value("${file.access.domin:http://localhost:8080}")
    private String serverDomin;
    @Autowired
    private SimpMessageSendingOperations messagingTemplate;
    @Autowired
    private PrivateMessageService privateMessageService;
    @Autowired
    private GroupMessageService groupMessageService;
    @Autowired
    private OfflineMessageService offlineMessageService;
    @Autowired
    private UserMapper userMapper;

    /**
     * 私聊消息处理
     * 前端发送到 /app/chat/private
     */
    @MessageMapping("/chat/private")
    public void sendPrivateMessage(@Payload PrivateMessage message,Principal principal){
        Long senderId = Long.parseLong(principal.getName());
        message.setSenderId(senderId);
        message.setSendTime(LocalDateTime.now());

        Long receiverId = message.getReceiverId();
        System.out.println(receiverId);

        log.info("收到私聊消息 from={} to={} content={}", senderId, receiverId, message.getContent());

        //1.保存消息到数据库
        privateMessageService.save(message);

        //2.判断对方是否在线
        boolean isOnline = WebEventListener.isUserOnline(receiverId);
        System.out.println("用户："+receiverId+"在线状态："+isOnline);
        if (isOnline){
            //在线实时推送
            System.out.println("进入实时推送函数===============");
            messagingTemplate.convertAndSendToUser(receiverId.toString(),"/queue/private",message);
        }else {
            //不在线则存入离线消息表
            offlineMessageService.saveOfflineMessage(receiverId,"private",senderId,message.getContent());
        }
    }

    /**
     * 群聊消息处理
     * 前端发送到 /app/chat/group
     */
    @MessageMapping("/chat/group")
    public void sendGroupMessage(@Payload GroupMessage message,
                                 @Header("simpSessionAttributes") Map<String,Object> sessionAttrs){
        Long senderId = Long.parseLong(sessionAttrs.get("userId").toString());
        message.setSenderId(String.valueOf(senderId));
        message.setSendTime(LocalDateTime.now());

        User sender = userMapper.selectById(senderId);
        if (sender == null)throw new RuntimeException("用户不存在");
        //构建完整信息VO
        GroupMessageVO msgVO = new GroupMessageVO();
        msgVO.setGroupId(message.getGroupId());
        msgVO.setSenderId(String.valueOf(message.getSenderId()));
        msgVO.setSenderNickname(sender.getNickname());
        if (sender.getUserPic() != null && !sender.getUserPic().isEmpty()) {
            if (!sender.getUserPic().startsWith("http")) {
                msgVO.setSenderAvatar(serverDomin + "/file/access/" + sender.getUserPic());
            } else {
                msgVO.setSenderAvatar(sender.getUserPic());
            }
        } else {
            msgVO.setSenderAvatar(serverDomin + "/file/access/"+"avatar/default.png"); // 或者设置默认头像URL
        }
        msgVO.setContent(message.getContent());
        msgVO.setMsgType(message.getMsgType());
        msgVO.setSendTime(message.getSendTime());

        log.info("群聊消息 groupId={} sender={} content={}", message.getGroupId(), senderId, message.getContent());

        //1.保存群聊消息
        groupMessageService.save(message);

        //2.推送到群组主题（topic）
        messagingTemplate.convertAndSend("/topic/group/"+message.getGroupId(),msgVO);
    }

    /**
     * 用户订阅自己的队列时触发，可用于发送历史或离线消息
     */
    @SubscribeMapping("/queue/private")
    public void sendOfflineMessage(@Header("simpSessionAttributes") Map<String,Object> sessionAttrs){
        System.out.println("进入sendOfflineMessage函数，触发私人离线消息订阅");
        Long userId = Long.parseLong(sessionAttrs.get("userId").toString());
        var offlineList = offlineMessageService.getOfflineMessage(userId);
        offlineList.forEach(msg -> {
            messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/private", msg);
//            offlineMessageService.deleteById(msg.getId());
            offlineMessageService.removeById(msg.getId());
        });
    }

}
