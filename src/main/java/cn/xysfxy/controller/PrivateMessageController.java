package cn.xysfxy.controller;

import cn.xysfxy.entity.PrivateMessage;
import cn.xysfxy.entity.Result;
import cn.xysfxy.services.PrivateMessageService;
import cn.xysfxy.utils.MyUtils;
import cn.xysfxy.utils.ThreadLocalUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/messages")
public class PrivateMessageController {
    @Autowired
    private PrivateMessageService privateMessageService;

    /**
     * 获取指定用户的消息
     */
    @GetMapping("/history/{friendId}")
    public Result<IPage<PrivateMessage>> getHistoryMessage(
            @PathVariable String friendId,@RequestParam(defaultValue = "1") int page,@RequestParam(defaultValue = "20") int pageSize){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        IPage<PrivateMessage> messages = privateMessageService.getHistoryMessages(currentUserId,friendId,page,pageSize);
        return Result.success(messages);
    }

    /**
     * 获取最近的所有的消息（用于初始化聊天记录）
     */
    @GetMapping("/recent")
    public Result<List<PrivateMessage>> getRecentMessages(@RequestParam(defaultValue = "7") int days){
        Long currentUSerId = MyUtils.getAuthenticatedUserId();
        List<PrivateMessage> messages = privateMessageService.getRecentMessages(currentUSerId,days);
        return Result.success(messages);
    }

    /**
     * 获取每个联系人的未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String,Long>> getUnreadCount(){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        Map<String,Long> unreadCount = privateMessageService.getUnreadCountByUserId(currentUserId);
        return Result.success(unreadCount);
    }

    /**
     * 将与某个联系人的消息标记为已读
     */
    @PostMapping("/mark-read/{friendId}")
    public Result markMessageAsRead(@PathVariable String friendId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        privateMessageService.markMessagesAsRead(currentUserId,Long.valueOf(friendId));
        return Result.success();
    }
}
