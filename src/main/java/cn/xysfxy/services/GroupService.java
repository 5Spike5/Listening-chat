package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.CreateGroupRequestDTO;
import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.VO.GroupVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface GroupService extends IService<Group> {
    List<GroupVO> getMyGroups(Long currentUserId);
}
