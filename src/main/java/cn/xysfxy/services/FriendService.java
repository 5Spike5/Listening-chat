package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.FriendListDTO;
import cn.xysfxy.entity.Friend;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface FriendService extends IService<Friend> {
    List<FriendListDTO> getFriendsListByUserId(java.lang.Long userId);
}
