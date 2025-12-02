package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.DTO.CreateGroupRequestDTO;
import cn.xysfxy.entity.DTO.UpdateGroupNameRequestDTO;
import cn.xysfxy.entity.DTO.UpdateNoticeRequestDTO;
import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.VO.GroupDetailVO;
import cn.xysfxy.entity.VO.GroupVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.services.GroupMemberService;
import cn.xysfxy.services.GroupService;
import cn.xysfxy.utils.MyUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/group")
public class GroupController {
    @Autowired
    private GroupService groupService;
    @Value("${file.access.domin}")
    private String serverDomin;
    @Autowired
    private GroupMemberService groupMemberService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    /**
     * 创建群聊
     */
    @PostMapping("/create")
    public Result<GroupVO> createGroup(@RequestBody @Valid CreateGroupRequestDTO requestDTO){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        //1.创建实体对象
        Group group = new Group();
        group.setGroupName(requestDTO.getGroupName());
        group.setCreatorId(currentUserId);
        group.setNotice(requestDTO.getNotice());
        group.setCreateTime(LocalDateTime.now());
        group.setUpdateTime(LocalDateTime.now());
        group.setAvatarUrl(requestDTO.getAvatarUrl().trim().isEmpty()?"avatar/default-group.png":requestDTO.getAvatarUrl());
        group.setIsDelete(false);
        //2.保存群聊
        groupService.save(group);
        // 3. 将创建者加入群聊成员表
        GroupMember owner = new GroupMember();
        owner.setGroupId(group.getId());
        owner.setUserId(currentUserId);
        owner.setRole(GroupMemberRoleEnum.owner.getRole());
        owner.setJoinTime(LocalDateTime.now());
        owner.setIsMute(false);
        owner.setIsDelete(false);
        groupMemberService.save(owner);
        //4.将初始选中的好友添加进群
        AddGroupMembersRequestDTO addGroupMembersRequestDTO = new AddGroupMembersRequestDTO();
        addGroupMembersRequestDTO.setGroupId(String.valueOf(group.getId()));
        addGroupMembersRequestDTO.setUserIds(requestDTO.getMemberIds());
        groupMemberService.addMembersToGroup(addGroupMembersRequestDTO,currentUserId);
        System.out.println("创建群聊函数");
        //5.设置返回新群的前端VO信息
        GroupVO groupVO = buildGroupVO(group);
        //6.通知所有成员（包括群主）
        notifyGroupMembers(groupVO,requestDTO.getMemberIds(),currentUserId);
        return Result.success(groupVO);
    }

    /**
     * 解散群聊
     */
    @PostMapping("/dissolve/{groupId}")
    public Result<String> dissolveGroup(@PathVariable String groupId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        Long groupId_Long = Long.valueOf(groupId);
        groupService.update()
                .eq("group_id",groupId_Long)
                .eq("creator_id",currentUserId)
                .eq("is_delete",false)
                .set("is_delete",true);
        return Result.success("群聊已解散");
    }


    /**
     *  获取我的群聊列表
     */
    @GetMapping("/my")
    public Result<List<GroupVO>> getMygroups(){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        List<GroupVO> groupVOList = groupService.getMyGroups(currentUserId);
        groupVOList.forEach(groupVO -> {
            if (groupVO.getAvatarUrl() != null && !groupVO.getAvatarUrl().startsWith("http")) {
                groupVO.setAvatarUrl(serverDomin + "/file/access/" + groupVO.getAvatarUrl());
            }
        });
        return Result.success(groupVOList);
    }

    /**
     *  获取群详细信息
     */
    @GetMapping("/{groupId}/detail")
    public Result getGroupDetail(@PathVariable String groupId) {
        Long currentUserId = MyUtils.getAuthenticatedUserId();

        // 1. 获取群基本信息
        Group group = groupService.getById(groupId);
        if (group == null || group.getIsDelete()) {
            return Result.error("群聊不存在");
        }

        // 2. 获取当前用户在群中的角色
        GroupMember currentUserMember = groupMemberService.getOne(
                new QueryWrapper<GroupMember>()
                        .eq("group_id", groupId)
                        .eq("user_id", currentUserId)
                        .eq("is_delete", false)
        );

        if (currentUserMember == null) {
            return Result.error("您不在该群聊中");
        }

        // 3. 构建返回对象
        GroupDetailVO detailVO = buildGroupDetailVO(group, currentUserMember);
        return Result.success(detailVO);
    }


    /**
     * 更新群公告
     */
    @PostMapping("/{groupId}/notice")
    public Result updateGroupNotice(@PathVariable String groupId,@RequestBody UpdateNoticeRequestDTO requestDTO){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        // 验证权限（群主或管理员）
        GroupMember member = groupMemberService.getOne(new QueryWrapper<GroupMember>()
                .eq("group_id",groupId)
                .eq("user_id",currentUserId)
                .eq("is_delete",false)
        );

        if (member == null)return Result.error("您不在该群聊中");
        if (!member.getRole().equals(GroupMemberRoleEnum.owner.getRole()) &&
                !member.getRole().equals(GroupMemberRoleEnum.admin.getRole())) {
            return Result.error("只有群主和管理员可以修改群公告");
        }
        Group group = groupService.getById(groupId);
        if (group == null) {
            return Result.error("群聊不存在");
        }
        group.setNotice(requestDTO.getNotice());
        boolean updated = groupService.updateById(group);
        if (updated) {
            return Result.success("群公告更新成功");
        } else {
            return Result.error("群公告更新失败");
        }
    }
    /**
     * 更新群名称
     */
    @PostMapping("/{groupId}/name")
    public Result updateGroupName(
            @PathVariable String groupId,
            @RequestBody UpdateGroupNameRequestDTO request) {

        Long currentUserId = MyUtils.getAuthenticatedUserId();

        // 验证权限（群主或管理员）
        GroupMember member = groupMemberService.getOne(
                new QueryWrapper<GroupMember>()
                        .eq("group_id", groupId)
                        .eq("user_id", currentUserId)
                        .eq("is_delete", false)
        );

        if (member == null) {
            return Result.error("您不在该群聊中");
        }

        if (!member.getRole().equals(GroupMemberRoleEnum.owner.getRole()) &&
                !member.getRole().equals(GroupMemberRoleEnum.admin.getRole())) {
            return Result.error("只有群主和管理员可以修改群名称");
        }

        Group group = groupService.getById(groupId);
        if (group == null) {
            return Result.error("群聊不存在");
        }

        group.setGroupName(request.getGroupName());
        boolean updated = groupService.updateById(group);

        if (updated) {
            return Result.success("群名称更新成功");
        } else {
            return Result.error("群名称更新失败");
        }
    }



    private GroupDetailVO buildGroupDetailVO(Group group, GroupMember currentUserMember) {
        GroupDetailVO vo = new GroupDetailVO();

        // 基本群信息
        vo.setId(String.valueOf(group.getId()));
        vo.setGroupName(group.getGroupName());
        vo.setCreatorId(String.valueOf(group.getCreatorId()));
        vo.setNotice(group.getNotice());
        vo.setAvatarUrl("http://localhost:8080/file/access/"+group.getAvatarUrl());
        vo.setCreateTime(group.getCreateTime());
        vo.setMemberCount((int) groupMemberService.count(
                new QueryWrapper<GroupMember>()
                        .eq("group_id", group.getId())
                        .eq("is_delete", false)
        ));

        // 权限信息
        vo.setCurrentUserRole(GroupMemberRoleEnum.valueOf(currentUserMember.getRole()));
        vo.setCanEdit(currentUserMember.getRole().equals(GroupMemberRoleEnum.owner.getRole()) ||
                currentUserMember.getRole().equals(GroupMemberRoleEnum.admin.getRole()));
        vo.setCanManageMembers(vo.isCanManageMembers()); // 编辑和管理成员权限一致
        vo.setCanDissolve(currentUserMember.getRole().equals(GroupMemberRoleEnum.owner.getRole()));

        return vo;
    }
    /**
     * 构建GroupVO辅助方法
     */
    private GroupVO buildGroupVO(Group group){
        GroupVO groupVO =new GroupVO();
        groupVO.setId(String.valueOf(group.getId()));
        groupVO.setGroupName(group.getGroupName());
        groupVO.setCreatorId(String.valueOf(group.getCreatorId()));
        groupVO.setNotice(group.getNotice());
        groupVO.setAvatarUrl("http://localhost:8080/file/access/"+group.getAvatarUrl());
        groupVO.setCreateTime(group.getCreateTime());
        groupVO.setMemberCount((int) groupMemberService.count(new QueryWrapper<GroupMember>().eq("group_id",group.getId()).eq("is_delete",false)));

        return groupVO;
    }
    /**
     * 通知群成员有新群创建
     */
    private void notifyGroupMembers(GroupVO groupVO,List<String> memberIds,Long creatorId){
        //把群主也加入通知列表
        List<String> allUserIds = memberIds.stream()
                .filter(id -> !id.equals(String.valueOf(creatorId)))
                .toList();
        for (String userId : allUserIds){
            messagingTemplate.convertAndSendToUser(userId,"/queue/new-group",groupVO);
        }
        System.out.println("✅ 已通知 " + allUserIds.size() + " 个成员有新群创建: " + groupVO.getGroupName());
    }
}
