package cn.xysfxy.controller;

import cn.xysfxy.POJO.DTO.FriendRequestListDTO;
import cn.xysfxy.POJO.FriendRequest;
import cn.xysfxy.POJO.Result;
import cn.xysfxy.services.FriendRequestService;
import cn.xysfxy.utils.MyUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends/request")
public class FriendRequestController {
    @Autowired
    private FriendRequestService friendRequestService;

    /**
     * 发送好友申请
     * @param receiverId Long
     * @param message String
     * @return Result<T>
     */
    @PostMapping
    public Result<String> sendRequest(@RequestParam Long receiverId,@RequestParam(required = false) String message){
        Long senderId = MyUtils.getAuthenticatedUserId();
        friendRequestService.sendFriendRequest(senderId,receiverId, StringUtils.isNotBlank(message)?message:"我想添加你为好友");
        return Result.success("好友请求已发送");
    }

    /**
     * 获取收到的好友申请
     * @return Result<List<FriendsListDTO>>
     */
    @GetMapping
    public Result<List<FriendRequestListDTO>> getReceivedRequest(){
        Long userId = MyUtils.getAuthenticatedUserId();
        List<FriendRequestListDTO> requestList = friendRequestService.getReceivedRequests(userId);
        return Result.success(requestList);
    }

    /**
     * 通过前端获取好友请求的senderId同意好友申请
     * @param senderId Long
     * @return 已同意好友申请
     */
    @PostMapping("/{senderId}/accept")
    public Result<String> acceptRequest(@PathVariable Long senderId){
        System.out.println("当前用户是-------"+MyUtils.getAuthenticatedUsername());
        friendRequestService.handleRequest(senderId,true);
        return Result.success("已同意好友申请");
    }

    /**
     *
     * @param id Long
     * @return 已拒绝好友申请
     */
    @PostMapping("/{id}/reject")
    public Result<String> rejectRequest(@PathVariable Long id){
        friendRequestService.handleRequest(id,false);
        return Result.success("已拒绝好友申请");
    }

}
