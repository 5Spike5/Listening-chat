package cn.xysfxy.controller;

import cn.xysfxy.POJO.DTO.FriendListDTO;
import cn.xysfxy.POJO.DTO.FriendRequestListDTO;
import cn.xysfxy.POJO.Result;
import cn.xysfxy.services.FriendService;
import cn.xysfxy.utils.MyUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/friends")
public class FriendsController {

    private static final Logger log = LoggerFactory.getLogger(FriendsController.class);
    @Autowired
    private FriendService friendService;
    @Autowired
    private StringRedisTemplate redisTemplate;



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

}
