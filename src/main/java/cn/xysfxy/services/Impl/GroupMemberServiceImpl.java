package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.User;
import cn.xysfxy.entity.VO.GroupMemberVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.exception.BusinessException;
import cn.xysfxy.mapper.GroupMemberMapper;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.GroupMemberService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember>  implements GroupMemberService {
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private UserMapper userMapper;
    @Override
    public Map<String, Long> getUnreadCountsByUserId(Long currentUserId) {
        List<Map<String,Long>> rawList = groupMemberMapper.selectGroupUnreadCounts(currentUserId);
        return rawList.stream().collect(Collectors.toMap(
                item -> String.valueOf(item.get("groupId")),
                item -> ((Number) item.get("unreadCount")).longValue()
        ));
    }


    /**
     * 批量添加成员到群聊
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addMembersToGroup(AddGroupMembersRequestDTO requestDTO, Long currentUserId) {
        Long groupId = Long.valueOf(requestDTO.getGroupId());
        //1.将前端传的 List<String> 转成 List<Long>// distinct去重
        List<Long> userIds = requestDTO.getUserIds().stream().map(Long::valueOf).distinct().toList();
        // 2. 使用 UserMapper 直接查询数据库
        List<User> users = userMapper.selectByIds(userIds);
        // 3. 校验所有用户是否存在
        if (users.size() != userIds.size()){
            throw new BusinessException("部分用户不存在");//业务逻辑异常报错
        }
        // 4. 过滤掉已经是群成员的用户
        List<GroupMember> existingMembers = baseMapper.selectList(
                new QueryWrapper<GroupMember>()
                        .eq("group_id",groupId)
                        .in("user_id",userIds)
                        .eq("is_delete",0)
        );
        //      (1).只保留 userId（去掉其他字段）
        //      (2).转换成 Set，方便 快速判断某个 userId 是否已存在
        Set<Long> existingUserIds = existingMembers.stream()
                .map(GroupMember::getUserId)
                .collect(Collectors.toSet());
        List<Long> newUserIds = userIds.stream()
                .filter(id -> !existingUserIds.contains(id))
                .toList();
        if (newUserIds.isEmpty())throw new BusinessException("所有用户已在群聊中");
        //5.批量添加新成员
        List<GroupMember> newMembers = newUserIds.stream().map(userId ->{
            GroupMember member = new GroupMember();
            member.setGroupId(groupId);
            member.setUserId(userId);
            member.setRole(GroupMemberRoleEnum.MEMBER.getRole());// 默认普通成员
            member.setJoinTime(LocalDateTime.now());
            member.setIsMute(false);
            member.setIsDelete(false);
            return member;
        }).toList();
        //批量插入
        saveBatch(newMembers);
        System.out.printf(
                "成功添加 %d 个新用户到群聊 %d，操作者: %d%n",
                newUserIds.size(), groupId, currentUserId
        );

    }

    /**
     * 根据条件查询到群成员关系和成员信息等返回一个List
     */
    @Override
    public List<GroupMemberVO> getGroupMembers(String groupId) {
        return baseMapper.selectMembersWithUserInfo(Long.valueOf(groupId));
    }

    @Override
    public void updateLastReadTime(Long currentUserId, Long groupId, LocalDateTime time) {
        groupMemberMapper.updateLastReadTime(currentUserId,groupId,time);
    }

    /**
     * 验证当前用户是否在群组中
     */
    @Override
    public boolean isUserInGroup(Long currentUserId, Long groupId) {
        // MyBatis-Plus 的 count 查询
        long count = this.count(new QueryWrapper<GroupMember>()
                .eq("group_id",groupId)
                .eq("user_id",currentUserId)
                .eq("is_delete",0)
        );
        return count > 0;
    }


}
