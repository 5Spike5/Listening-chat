package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.Group;
import cn.xysfxy.mapper.GroupMapper;
import cn.xysfxy.services.GroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group>  implements GroupService {
}
