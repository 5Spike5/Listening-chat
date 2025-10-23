package cn.xysfxy.services;

import cn.xysfxy.POJO.DTO.FriendRequestListDTO;
import cn.xysfxy.POJO.FriendRequest;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface FriendRequestService extends IService<FriendRequest> {
    void sendFriendRequest(Long senderId, Long receiverId, String message);

    void handleRequest(Long senderId, boolean b);

    List<FriendRequestListDTO> getReceivedRequests(Long userId);
}
