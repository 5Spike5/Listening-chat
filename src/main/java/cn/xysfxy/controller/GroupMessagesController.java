package cn.xysfxy.controller;

import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.GroupMessage;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.VO.GroupMessageVO;
import cn.xysfxy.services.GroupMemberService;
import cn.xysfxy.services.GroupMessageService;
import cn.xysfxy.utils.MyUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/group/messages")
public class GroupMessagesController {
    @Autowired
    private GroupMessageService groupMessageService;
    @Autowired
    private GroupMemberService groupMemberService;

    /**
     * 获取群聊历史消息 API
     */
    @RequestMapping("/history/{groupId}")
    public Result<IPage<GroupMessageVO>> getHistoryGroupMessages(
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page ,
            @RequestParam(defaultValue = "20") int pageSize
    ){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        IPage<GroupMessageVO> messages = groupMessageService.getHistoryMessages(Long.valueOf(groupId),currentUserId,page,pageSize);

        return Result.success(messages);
    }


    /**
     * 群聊未读消息数量统计 API
     */
    @GetMapping("/unread-count")
    public Result<Map<String,Long>> getUnreadMessagesCountByGroup() {
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        Map<String, Long> result = groupMemberService.getUnreadCountsByUserId(currentUserId);
        return Result.success(result);
    }

    /**
     * 将群消息标记为已读
     */
    @PostMapping("/mark-read/{groupId}")
    public Result markMessageAsRead(@PathVariable String groupId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        groupMemberService.updateLastReadTime(currentUserId,Long.valueOf(groupId),LocalDateTime.now());
        return Result.success();
    }
}
