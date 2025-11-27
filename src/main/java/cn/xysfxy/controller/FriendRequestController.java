package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.FriendRequestDTO;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.VO.SearchUserVO;
import cn.xysfxy.services.FriendRequestService;
import cn.xysfxy.utils.MyUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends/request")
public class FriendRequestController {
    @Autowired
    private FriendRequestService friendRequestService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    private static final String FILE_BASE_URL = "http://localhost:8080/file/access/";
    /**
     * 发送好友申请
     * @param receiverId Long
     * @param message String
     * @return Result<T>
     */
    @PostMapping
    public Result<FriendRequestDTO> sendRequest(@RequestParam Long receiverId,@RequestParam(required = false) String message){
        Long senderId = MyUtils.getAuthenticatedUserId();
        FriendRequestDTO dto = friendRequestService.sendFriendRequest(senderId,receiverId, StringUtils.isNotBlank(message)?message:"我想添加你为好友");
        //实时推送给对方
        try {
            messagingTemplate.convertAndSendToUser(receiverId.toString(),"/queue/friend-request",dto);
        }catch (Exception e){
            System.out.println("好友申请推送失败，用户可能不在线====e="+e.getMessage());
        }
        return Result.success(dto);
    }

    /**
     * 获取收到的好友申请
     * @return Result<List<FriendsListDTO>>
     */
    @GetMapping
    public Result<List<FriendRequestDTO>> getReceivedRequest(){
        Long userId = MyUtils.getAuthenticatedUserId();
        List<FriendRequestDTO> requestList = friendRequestService.getReceivedRequests(userId);
        return Result.success(requestList);
    }

    /**
     * 通过前端获取好友请求的senderId同意好友申请
     * @param senderId Long
     * @return 已同意好友申请
     */
    @PostMapping("/{senderId}/accept")
    public Result<FriendRequestDTO> acceptRequest(@PathVariable String senderId){
        System.out.println("当前用户是-------"+MyUtils.getAuthenticatedUsername());
        FriendRequestDTO updatedDTO = friendRequestService.handleRequest(Long.valueOf(senderId),true);
        return Result.success(updatedDTO);
    }

    /**
     * 通过前端获取friend_request 表的主键拒绝好友申请
     * @param id Long
     * @return 已拒绝好友申请
     */
    @PostMapping("/{id}/reject")
    public Result<FriendRequestDTO> rejectRequest(@PathVariable String id){
        FriendRequestDTO updatedDTO = friendRequestService.handleRequest(Long.valueOf(id),false);
        return Result.success(updatedDTO);
    }

    /**
     * 通过前端关键字来搜索用户名，昵称或者邮箱
     */
    @GetMapping("/search")
    public Result<IPage<SearchUserVO>> searchUsers(@RequestParam String keyword,@RequestParam(defaultValue = "1") int page,@RequestParam(defaultValue = "20") int pageSize){
        System.out.println("进入searchUsers函数");
        System.out.println("keyword==="+keyword);
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        IPage<SearchUserVO> results = friendRequestService.searchUsers(keyword,currentUserId,page,pageSize);
        //返回前端之前拼接完整的头像url
        if (results != null && results.getRecords() != null){
            for (SearchUserVO user : results.getRecords()){
                user.setAvatar(FILE_BASE_URL + user.getAvatar());
            }
        }
        return Result.success(results);
    }

}
