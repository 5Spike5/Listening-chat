package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.FriendListDTO;
import cn.xysfxy.entity.Result;
import cn.xysfxy.services.FriendService;
import cn.xysfxy.utils.MyUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/friends")
public class FriendsController {

    private static final Logger log = LoggerFactory.getLogger(FriendsController.class);
    @Autowired
    private FriendService friendService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;


    /**
     * 获取当前用户的好友列表
     * GET /api/friends
     * @return 好友列表
     */
    @GetMapping
    public Result<List<FriendListDTO>> getFriends(){
        System.out.println("进入getFriends函数");
        Long userId = MyUtils.getAuthenticatedUserId();
        log.info("获取用户好友列表，UserId: {}", userId);
        List<FriendListDTO> friends = friendService.getFriendsListByUserId(userId);
        System.out.println(friends);
        return Result.success(friends);
    }

    @DeleteMapping("/remove/{friendId}")
    public Result deleteFriend(@PathVariable String friendId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
//        friendService.deleteFriend(currentUserId,friendId);
        // ✅ 推送给对方（被删除方）
        messagingTemplate.convertAndSendToUser(
                friendId,
                "/queue/friend-removed",
                Map.of(
                        "removerId", currentUserId.toString(),
                        "friendId", friendId,
                        "timestamp", System.currentTimeMillis()
                )
        );

        // ✅ 也推给自己（删除方）
        messagingTemplate.convertAndSendToUser(
                currentUserId.toString(),
                "/queue/friend-removed",
                Map.of(
                        "removerId", currentUserId.toString(),
                        "friendId", friendId,
                        "timestamp", System.currentTimeMillis()
                )
        );
        return Result.success("好友删除成功");
    }


}
