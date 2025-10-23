package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.ChatGroup;
import cn.xysfxy.mapper.ChatGroupMapper;
import cn.xysfxy.services.ChatGroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ChatGroupServiceImpl extends ServiceImpl<ChatGroupMapper, ChatGroup>  implements ChatGroupService{
}
