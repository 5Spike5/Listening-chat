package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.DTO.RemoveGroupMemberRequestDTO;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.VO.AvailableFriends;
import cn.xysfxy.entity.VO.GroupMemberVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.exception.BusinessException;
import cn.xysfxy.services.GroupMemberService;
import cn.xysfxy.utils.MyUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/group/member")
@Slf4j
public class GroupMemberController {
    @Autowired
    private GroupMemberService groupMemberService;

    /**
     * 将用户添加到群聊
     */
    @PostMapping("/add")
    public Result<List<GroupMemberVO>> addMemberToGroup(@RequestBody @Valid AddGroupMembersRequestDTO requestDTO){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        //将好友（们）添加到群聊
        groupMemberService.addMembersToGroup(requestDTO,currentUserId);
        //返回更新后的群成员列表
        List<GroupMemberVO> members = groupMemberService.getGroupMembers(requestDTO.getGroupId());
        return Result.success(members);
    }

    /**
     * 获取群成员列表
     */
    @GetMapping("/list/{groupId}")
    public Result getGroupMembers(@PathVariable String groupId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        //验证当前用户是否在群中
        boolean isInGroup = groupMemberService.isUserInGroup(currentUserId,Long.valueOf(groupId));
        if (!isInGroup)return Result.error("你不是该群成员，无权查看成员列表");
        List<GroupMemberVO> members = groupMemberService.getGroupMembers(groupId);
        List<GroupMemberVO> processedMembers = members.stream().map(member->{
            GroupMemberVO newMember = new GroupMemberVO();
            BeanUtils.copyProperties(member,newMember);
            // 只处理userPic
            if (newMember.getUserPic() != null && !newMember.getUserPic().startsWith("http")) {
                newMember.setUserPic("http://localhost:8080/file/access/"+newMember.getUserPic());
            }
            return newMember;
        }).toList();
        return Result.success(processedMembers);
    }

    /**
     * 将用户从群聊中移除
     */
    @PostMapping("/remove")
    public Result<List<GroupMemberVO>> removeMemberFromGroup(@RequestBody @Valid RemoveGroupMemberRequestDTO requestDTO){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        //验证当前用户是否在群中
        boolean isInGroup = groupMemberService.isUserInGroup(currentUserId,Long.valueOf(requestDTO.getGroupId()));
        if (!isInGroup)throw new BusinessException("无法进行此操作，你不在本群");
        //验证当前用户权限
        String role = groupMemberService.lambdaQuery()
                .eq(GroupMember::getGroupId,Long.valueOf(requestDTO.getGroupId()))
                .eq(GroupMember::getUserId,currentUserId)
                .eq(GroupMember::getIsDelete,false)
                .select(GroupMember::getRole)
                .oneOpt()// 返回 Optional<GroupMember>
                .map(GroupMember::getRole)// 取出 role
                .orElse(null);// 如果不存在则返回 null
        if (role == null || role.isEmpty()) throw new BusinessException("用户不在该群中或角色信息不存在");
        if (GroupMemberRoleEnum.member.getRole().equals(role)) throw new BusinessException("只有群主和管理员可以执行此操作");
        else if (GroupMemberRoleEnum.owner.getRole().equals(role)) throw new BusinessException("不能移除群主");

        //执行移除操作
        groupMemberService.update()
                .eq("group_id",requestDTO.getGroupId())
                .eq("user_id",requestDTO.getTargetUserId())
                .eq("id_delete",false)
                .set("is_delete",true);
        return Result.success(groupMemberService.getGroupMembers(requestDTO.getGroupId()));
    }
    /**
     * 退出群聊（自己退出）
     */
    @PostMapping("/quit/{groupId}")
    public Result<List<GroupMemberVO>> quitGroup(@PathVariable String groupId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        Long groupId_Long = Long.valueOf(groupId);
        if (!groupMemberService.isUserInGroup(currentUserId,groupId_Long))throw new BusinessException("操作失败，用户不在本群聊");
        groupMemberService.lambdaUpdate()
                .eq(GroupMember::getGroupId,groupId_Long)
                .eq(GroupMember::getUserId,currentUserId)
                .eq(GroupMember::getIsDelete,false)
                .set(GroupMember::getIsDelete,true);
        return Result.success(groupMemberService.getGroupMembers(groupId));
    }

    @GetMapping("/{groupId}/available-friends")
    public Result <List<AvailableFriends>> getAvailableFriends(@PathVariable String groupId){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        List<AvailableFriends> availableFriends = groupMemberService.getAvailableFriends(currentUserId,Long.valueOf(groupId));
        return Result.success(availableFriends);
    }

    /* TODO  设置/取消管理员*/


}
