package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.DTO.FriendListDTO;
import cn.xysfxy.POJO.DTO.FriendRequestListDTO;
import cn.xysfxy.POJO.Friend;
import cn.xysfxy.mapper.FriendMapper;
import cn.xysfxy.services.FriendService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend>  implements FriendService {
    @Autowired
    private FriendMapper friendMapper;
    @Override
    public List<FriendListDTO> getFriendsListByUserId(Long userId) {
        return friendMapper.getFriendsListByUserId(userId);
    }
}
