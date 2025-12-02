package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.AddGroupMembersRequestDTO;
import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.VO.AvailableFriends;
import cn.xysfxy.entity.VO.GroupMemberVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface GroupMemberService extends IService<GroupMember> {
    Map<String, Long> getUnreadCountsByUserId(Long currentUserId);

    boolean isUserInGroup(Long currentUserId, Long groupId);

    void addMembersToGroup(AddGroupMembersRequestDTO requestDTO, Long currentUserId);

    List<GroupMemberVO> getGroupMembers(String groupId);

    void updateLastReadTime(Long currentUserId, Long aLong, LocalDateTime now);

    List<AvailableFriends> getAvailableFriends(Long currentUserId, Long aLong);
}
