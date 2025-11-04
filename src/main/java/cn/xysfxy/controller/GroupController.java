package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.DTO.CreateGroupRequestDTO;
import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.VO.GroupVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.services.GroupMemberService;
import cn.xysfxy.services.GroupService;
import cn.xysfxy.utils.MyUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/group")
public class GroupController {
    @Autowired
    private GroupService groupService;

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
        group.setIsDelete(false);
        //2.保存群聊
        groupService.save(group);
        // 3. 将创建者加入群聊成员表
        GroupMember owner = new GroupMember();
        owner.setGroupId(group.getId());
        owner.setUserId(currentUserId);
        owner.setRole(GroupMemberRoleEnum.OWNER.getRole());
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
        return Result.success(groupVOList);
    }



//    Settings=================================Settings

    /**
     * TODO 更新群公告
     */
//    @PostMapping("/settings/notice")



    /**
     * TODO 更新群头像
     */
//    @PostMapping("/settings/avatar")

    /**
     * 构建GroupVO辅助方法
     */
    private GroupVO buildGroupVO(Group group){
        GroupVO groupVO =new GroupVO();
        groupVO.setId(String.valueOf(group.getId()));
        groupVO.setGroupName(group.getGroupName());
        groupVO.setCreatorId(String.valueOf(group.getCreatorId()));
        groupVO.setNotice(group.getNotice());
        groupVO.setAvatarUrl(group.getAvatarUrl());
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
