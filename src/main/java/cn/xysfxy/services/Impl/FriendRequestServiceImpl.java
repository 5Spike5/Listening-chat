package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.DTO.FriendRequestListDTO;
import cn.xysfxy.entity.Friend;
import cn.xysfxy.entity.FriendRequest;
import cn.xysfxy.mapper.FriendMapper;
import cn.xysfxy.mapper.FriendRequestMapper;
import cn.xysfxy.services.FriendRequestService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FriendRequestServiceImpl extends ServiceImpl<FriendRequestMapper, FriendRequest>  implements FriendRequestService {
    @Autowired
    private FriendMapper friendMapper;

    /**
     * 添加好友
     * @param senderId 申请人
     * @param receiverId 被申请人
     * @param message 介绍信息
     */
    @Override
    public void sendFriendRequest(Long senderId, Long receiverId, String message) {
        //检查是否已存在未处理的请求
        long count = lambdaQuery()
                .eq(FriendRequest::getSenderId,senderId)
                .eq(FriendRequest::getReceiverId,receiverId)
                .eq(FriendRequest::getStatus,0)
                .count();
        if (count > 0){
            throw  new RuntimeException("已发送过好友请求，请等待对方处理");
        }

        FriendRequest req = new FriendRequest();
        req.setSenderId(senderId);
        req.setReceiverId(receiverId);
        req.setMessage(message);
        req.setStatus(0);
        req.setCreateTime(LocalDateTime.now());
//        friendRequestMapper.insert(req);
        save(req);
    }

    /**
     * 处理是否同意，若同意则friend_request表中setStatus为1，并且在friend表中添加两条信息,拒绝则2
     * @param senderId 申请人ID
     * @param accept boolean 是否同意
     */
    @Override
    public void handleRequest(Long senderId, boolean accept) {
        FriendRequest req = getById(senderId);
        if (req == null || req.getStatus() != 0){
            throw new RuntimeException("该好友请求不存在或已被处理");
        }

        //记录存在且并未处理
        req.setStatus(accept?1:2);
        req.setHandleTime(LocalDateTime.now());
        updateById(req);

        //同意则在friend中插入两条记录
        if (accept){
            Friend friendShip1 = new Friend(null,req.getSenderId(), req.getReceiverId(), null,1,LocalDateTime.now(),LocalDateTime.now(),false);
            Friend friendShip2 = new Friend(null,req.getReceiverId(),req.getSenderId() , null,1,LocalDateTime.now(),LocalDateTime.now(),false);
            friendMapper.insert(friendShip1);
            friendMapper.insert(friendShip2);
        }
    }

    @Override
    public List<FriendRequestListDTO> getReceivedRequests(Long userId) {
        return friendMapper.getReceivedRequests(userId);
    }
}
