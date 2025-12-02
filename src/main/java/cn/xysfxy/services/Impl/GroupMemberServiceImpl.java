package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.User;
import cn.xysfxy.entity.VO.AvailableFriends;
import cn.xysfxy.entity.VO.GroupMemberVO;
import cn.xysfxy.entity.VO.GroupVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.exception.BusinessException;
import cn.xysfxy.mapper.GroupMapper;
import cn.xysfxy.mapper.GroupMemberMapper;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.GroupMemberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember>  implements GroupMemberService {
    @Value("${file.access.domin:http://localhost:8080}")
    private String serverDomin;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private GroupMapper groupMapper;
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
     * 通用批量添加成员（创建群和拉人都用这一个！）
     * 支持：拉回被踢的人 + 实时推送 + 权限校验 + 并发安全
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addMembersToGroup(AddGroupMembersRequestDTO requestDTO, Long currentUserId) {
        Long groupId = Long.valueOf(requestDTO.getGroupId());
        //1.校验群是否存在+操作者权限
        Group group = groupMapper.selectById(groupId);
        if (group == null || group.getIsDelete())throw new BusinessException("群聊不存在或已被解散");

        //2. 权限校验（创建群时 currentUserId 是群主，无需校验）
        boolean isCreator = currentUserId.equals(group.getCreatorId());
        if (!isCreator){
            // 不是创建者 → 必须是管理员才能拉人
            GroupMember operator = baseMapper.selectOne(
                    new LambdaQueryWrapper<GroupMember>()
                            .eq(GroupMember::getGroupId,groupId)
                            .eq(GroupMember::getUserId,currentUserId)
                            .eq(GroupMember::getIsDelete,false)
            );
            if (operator == null)throw new BusinessException("您不在该群聊中");
            if (!GroupMemberRoleEnum.owner.getRole().equals(operator.getRole())
                    && !GroupMemberRoleEnum.admin.getRole().equals(operator.getRole())) {
                throw new BusinessException("只有群主和管理员可以拉人");
            }
        }


        // 3.处理用户ID列表：将前端传的 List<String> 转成 List<Long>// distinct去重
        List<Long> userIds = requestDTO.getUserIds().stream()
                .map(Long::valueOf)
                .distinct()
                .filter(id ->!id.equals(currentUserId))
                .toList();
        if (userIds.isEmpty()) {
            throw new BusinessException("没有有效的用户可添加");
        }
        //if (userIds.isEmpty()) return; // 创建群时可能传空，正常

        // 4. 校验用户是否存在
        List<User> users = userMapper.selectByIds(userIds);
        if (users.size() != userIds.size()) {
            throw new BusinessException("部分用户不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        List<GroupMember> toInsert = new ArrayList<>(); // 新增列表
        List<GroupMember> toRevive = new ArrayList<>(); // 复活列表

        // 5. 查询这些用户在该群的所有记录（包括被删的！）
        List<GroupMember> allRecords = baseMapper.selectList(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, groupId)
                        .in(GroupMember::getUserId, userIds)
        );
        Map<Long, GroupMember> recordMap = allRecords.stream()
                .collect(Collectors.toMap(GroupMember::getUserId, gm -> gm, (a, b) -> a));
        for (Long userId : userIds) {
            GroupMember record = recordMap.get(userId);

            if (record == null) {
                // 完全新成员 → 插入
                GroupMember newMember = new GroupMember();
                newMember.setGroupId(groupId);
                newMember.setUserId(userId);
                newMember.setRole(GroupMemberRoleEnum.member.getRole());
                newMember.setJoinTime(now);
                newMember.setIsMute(false);
                newMember.setIsDelete(false);
                toInsert.add(newMember);
            } else if (record.getIsDelete()) {
                // 老成员被踢/退群 → 复活
                record.setIsDelete(false);
                record.setJoinTime(now); // 重新加入时间
                record.setRole(GroupMemberRoleEnum.member.getRole());
                record.setIsMute(false);
                toRevive.add(record);
            }
            // else: 已经在群里且未删除 → 什么都不做
        }

        // 6. 批量操作
        if (!toInsert.isEmpty()) this.saveBatch(toInsert);
        if (!toRevive.isEmpty()) this.updateBatchById(toRevive);

        int addedCount = toInsert.size() + toRevive.size();
        if (addedCount == 0) return; // 都在群里了

        // 7. 实时推送：新成员立刻看到群！
        GroupVO groupVO = buildGroupVO(group);
        List<Long> notifiedUsers = Stream.concat(
                toInsert.stream().map(GroupMember::getUserId),
                toRevive.stream().map(GroupMember::getUserId)
        ).toList();

        for (Long userId : notifiedUsers) {
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(userId),
                    "/queue/new-group",
                    groupVO
            );
        }

        System.out.printf("成功添加/复活 %d 人到群 %d，操作者: %d%n", addedCount, groupId, currentUserId);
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

    @Override
    public List<AvailableFriends> getAvailableFriends(Long currentUserId, Long groupId) {
        return groupMemberMapper.getAvailableFriends(currentUserId,groupId);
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

    /**
     * 构建 GroupVO（用于推送给新成员，让他们立刻看到新群）
     */
    private GroupVO buildGroupVO(Group group) {
        GroupVO vo = new GroupVO();

        vo.setId(String.valueOf(group.getId()));
        vo.setGroupName(group.getGroupName());
        vo.setCreatorId(String.valueOf(group.getCreatorId()));
        vo.setNotice(group.getNotice() != null ? group.getNotice() : "");

        // 头像处理（你之前有这个逻辑）
        String avatarUrl = group.getAvatarUrl();
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            avatarUrl = "avatar/default-group.png";
        }
        if (!avatarUrl.startsWith("http")) {
            avatarUrl = serverDomin + "/file/access/" + avatarUrl;
        }
        vo.setAvatarUrl(avatarUrl);

        vo.setCreateTime(group.getCreateTime());

        // 关键：成员数要实时计算（包括刚加的人）
        int memberCount = Math.toIntExact(baseMapper.selectCount(
                new LambdaQueryWrapper<GroupMember>()
                        .eq(GroupMember::getGroupId, group.getId())
                        .eq(GroupMember::getIsDelete, false)
        ));
        vo.setMemberCount(memberCount);

        return vo;
    }
}
