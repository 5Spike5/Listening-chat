package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.DTO.FriendListDTO;
import cn.xysfxy.entity.DTO.FriendRequestDTO;
import cn.xysfxy.entity.Friend;
import cn.xysfxy.entity.FriendRequest;
import cn.xysfxy.entity.User;
import cn.xysfxy.entity.VO.SearchUserVO;
import cn.xysfxy.mapper.FriendMapper;
import cn.xysfxy.mapper.FriendRequestMapper;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.FriendRequestService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FriendRequestServiceImpl extends ServiceImpl<FriendRequestMapper, FriendRequest>  implements FriendRequestService {
    @Autowired
    private FriendMapper friendMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    /**
     * 添加好友
     * @param senderId 申请人
     * @param receiverId 被申请人
     * @param message 介绍信息
     */
    @Override
    public FriendRequestDTO sendFriendRequest(Long senderId, Long receiverId, String message) {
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
        save(req);
        //构造返回DTO
        User sender = userMapper.selectById(senderId);
        FriendRequestDTO dto = new FriendRequestDTO();
        dto.setId(String.valueOf(req.getId()));
        dto.setSenderId(String.valueOf(senderId));
        dto.setSenderUsername(sender.getUsername());
        dto.setSenderNickname(sender.getNickname());
        dto.setSenderAvatar(sender.getUserPic());
        dto.setMessage(req.getMessage());
        dto.setStatus(req.getStatus());
        dto.setCreateTime(req.getCreateTime());

        // ✅ 新增：将处理结果推送给请求发送方
        messagingTemplate.convertAndSendToUser(
                req.getSenderId().toString(),
                "/queue/friend-request-update",
                dto
        );

        // ✅ 新增：将处理结果推送给请求接收方（当前处理者）
        messagingTemplate.convertAndSendToUser(
                req.getReceiverId().toString(),
                "/queue/friend-request-update",
                dto
        );

        return dto;
    }

    /**
     * 处理好友请求（同意或拒绝）
     * 若同意则 friend_request 表中 setStatus = 1，并在 friend 表中添加两条记录；
     * 若拒绝则 setStatus = 2。
     *
     * @param requestId 好友请求表主键
     * @param accept    是否同意
     * @return 处理后的好友请求信息（DTO）
     */
    @Override
    public FriendRequestDTO handleRequest(Long requestId, boolean accept) {
        FriendRequest req = getById(requestId);
        if (req == null || req.getStatus() != 0){
            throw new RuntimeException("该好友请求不存在或已被处理");
        }

        //记录存在且并未处理
        req.setStatus(accept?1:2);
        req.setHandleTime(LocalDateTime.now());
        updateById(req);

        //同意则在friend中插入两条记录
        if (accept){
            //检查是否已存在好友关系
            Friend existingFriendShip = friendMapper.selectOne(new QueryWrapper<Friend>()
                    .eq("user_id",req.getSenderId())
                    .eq("friend_id",req.getReceiverId())
            );
            if (existingFriendShip != null){
                existingFriendShip.setIsDelete(false);//激活逻辑删除的好友
                friendMapper.updateById(existingFriendShip);
            }else {
                //插入新的好友关系
                Friend friendShip1 = new Friend(null,req.getSenderId(), req.getReceiverId(), null,1,LocalDateTime.now(),LocalDateTime.now(),false);
                Friend friendShip2 = new Friend(null,req.getReceiverId(),req.getSenderId() , null,1,LocalDateTime.now(),LocalDateTime.now(),false);
                friendMapper.insert(friendShip1);
                friendMapper.insert(friendShip2);
            }


            //查询好友信息（用于推送）
            User sender = userMapper.selectById(req.getSenderId());
            User receiver = userMapper.selectById(req.getReceiverId());
            //推给双方
            messagingTemplate.convertAndSendToUser(req.getSenderId().toString(),"/queue/new-friend",new FriendListDTO(receiver));
            messagingTemplate.convertAndSendToUser(req.getReceiverId().toString(),"/queue/new-friend",new FriendListDTO(sender));

        }
        //构造DTO返回前端
        FriendRequestDTO dto = new FriendRequestDTO();
        dto.setId(String.valueOf(req.getId()));
        dto.setSenderId(String.valueOf(req.getSenderId()));
        dto.setMessage(req.getMessage());
        dto.setStatus(req.getStatus());
        dto.setCreateTime(req.getCreateTime());
        dto.setHandleTime(req.getHandleTime());
        //查询申请人用户信息（头像，昵称等）
        User sender = userMapper.selectById(req.getSenderId());
        if (sender != null){
            dto.setSenderUsername(sender.getUsername());
            dto.setSenderNickname(sender.getNickname());
            dto.setSenderAvatar(sender.getUserPic());
        }

        return dto;
    }

    @Override
    public List<FriendRequestDTO> getReceivedRequests(Long userId) {
        return friendMapper.getReceivedRequests(userId);
    }

    /**
     * 搜索用户
     * @param keyword 前端传入的关键词，用户名-昵称-邮箱
     * @param currentUserId 当前userId
     * @return 返回用户信息
     */
    @Override
    public IPage<SearchUserVO> searchUsers(String keyword, Long currentUserId,int page,int pageSize) {
        //1.创建分页对象
        Page<User> userPage = new Page<>(page,pageSize);
        // 2. 构建查询条件（使用分页查询）
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                .lambda()
                .ne(User::getId, currentUserId)
                .and(wrapper -> wrapper
                        .like(User::getUsername,"%"+ keyword+"%")
                        .or()
                        .like(User::getNickname, "%"+ keyword+"%")
                        .or()
                        .like(User::getEmail, "%"+ keyword+"%")
                );
        //3.执行分页查询
        IPage<User> userIPage = userMapper.selectPage(userPage, queryWrapper);
        List<User> users = userIPage.getRecords();
        System.out.println("users=" + users);
        //4.获取当前用户的好友ID表
        List<Long> friendIds = friendMapper.selectList(new QueryWrapper<Friend>()
                .lambda()
                .eq(Friend::getUserId,currentUserId))
                .stream()
                .map(Friend::getFriendId).toList();
        //3.转换为VO并设置isFriend
        List<SearchUserVO> voList = users.stream().map(user ->{
            SearchUserVO vo = new SearchUserVO();
            vo.setId(String.valueOf(user.getId()));
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setEmail(user.getEmail());
            vo.setGender(user.getGender());
            vo.setAvatar(user.getUserPic());
            //TODO 在线状态暂未制作
            vo.setIsOnline(false);
            vo.setIsFriend(friendIds.contains(user.getId()));
            return vo;
        }).toList();
        //6.创建返回的分页对象
        Page<SearchUserVO> resultPage = new Page<>(page,pageSize);
        resultPage.setRecords(voList);// 设置当前页的数据列表
        resultPage.setTotal(userIPage.getTotal());// 设置总记录数
//        resultPage.setCurrent(userIPage.getCurrent());// 设置当前页码
//        resultPage.setSize(userIPage.getSize());// 设置每页大小
        return resultPage;
    }
}
