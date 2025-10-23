package cn.xysfxy.services;

import cn.xysfxy.POJO.DTO.FriendListDTO;
import cn.xysfxy.POJO.DTO.FriendRequestListDTO;
import cn.xysfxy.POJO.Friend;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface FriendService extends IService<Friend> {
    List<FriendListDTO> getFriendsListByUserId(java.lang.Long userId);
}
