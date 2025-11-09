package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.FriendRequestDTO;
import cn.xysfxy.entity.FriendRequest;
import cn.xysfxy.entity.VO.SearchUserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface FriendRequestService extends IService<FriendRequest> {
    FriendRequestDTO sendFriendRequest(Long senderId, Long receiverId, String message);

    FriendRequestDTO handleRequest(Long senderId, boolean b);

    List<FriendRequestDTO> getReceivedRequests(Long userId);

    IPage<SearchUserVO> searchUsers(String keyword, Long currentUserId, int page,int pageSize);
}
