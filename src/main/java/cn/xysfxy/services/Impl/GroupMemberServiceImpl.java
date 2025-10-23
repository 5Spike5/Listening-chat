package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.Friend;
import cn.xysfxy.POJO.GroupMember;
import cn.xysfxy.mapper.FriendMapper;
import cn.xysfxy.mapper.GroupMemberMapper;
import cn.xysfxy.services.FriendService;
import cn.xysfxy.services.GroupMemberService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember>  implements GroupMemberService {
}
