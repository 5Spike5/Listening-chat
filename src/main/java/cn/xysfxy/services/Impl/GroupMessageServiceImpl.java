package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.Friend;
import cn.xysfxy.POJO.GroupMessage;
import cn.xysfxy.mapper.FriendMapper;
import cn.xysfxy.mapper.GroupMessageMapper;
import cn.xysfxy.services.FriendService;
import cn.xysfxy.services.GroupMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class GroupMessageServiceImpl extends ServiceImpl<GroupMessageMapper, GroupMessage>  implements GroupMessageService {
}
