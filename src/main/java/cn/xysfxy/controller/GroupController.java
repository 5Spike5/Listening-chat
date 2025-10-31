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
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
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
    /**
     * 创建群聊
     */
    @PostMapping("/create")
    public Result<String> createGroup(@RequestBody @Valid CreateGroupRequestDTO requestDTO){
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
        return Result.success("创建成功");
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
}
