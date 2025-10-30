package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.GroupMessage;
import cn.xysfxy.mapper.GroupMessageMapper;
import cn.xysfxy.services.GroupMessageService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.*;
import java.util.Map;

@Service
public class GroupMessageServiceImpl extends ServiceImpl<GroupMessageMapper, GroupMessage>  implements GroupMessageService {
    @Autowired
    private GroupMessageMapper groupMessageMapper;
    /**
     * 获取历史群聊消息
     */
    @Override
    public IPage<GroupMessage> getHistoryMessages(Long groupId, Long currentUserId,int page,int pageSize) {
        //创建分页对象
        Page<GroupMessage> groupMessagePage = new Page<>(page,pageSize);
        //查询条件
        QueryWrapper<GroupMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id",groupId)
                .orderByDesc("send_time");
        return baseMapper.selectPage(groupMessagePage,queryWrapper);
    }

}
