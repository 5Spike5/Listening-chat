package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.DTO.CreateGroupRequestDTO;
import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.VO.GroupVO;
import cn.xysfxy.mapper.GroupMapper;
import cn.xysfxy.mapper.GroupMemberMapper;
import cn.xysfxy.services.GroupService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group>  implements GroupService {

    @Autowired
    private GroupMapper groupMapper;


    /**
     * 获取与我有关的所有群聊
     */
    @Override
    public List<GroupVO> getMyGroups(Long currentUserId) {
        return groupMapper.getMyGroups(currentUserId);
    }


}
