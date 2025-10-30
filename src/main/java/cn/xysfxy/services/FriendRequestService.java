package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.FriendRequestListDTO;
import cn.xysfxy.entity.FriendRequest;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface FriendRequestService extends IService<FriendRequest> {
    void sendFriendRequest(Long senderId, Long receiverId, String message);

    void handleRequest(Long senderId, boolean b);

    List<FriendRequestListDTO> getReceivedRequests(Long userId);
}
