package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.GroupMessage;
import cn.xysfxy.entity.User;
import cn.xysfxy.entity.VO.GroupMessageVO;
import cn.xysfxy.mapper.GroupMessageMapper;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.GroupMessageService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.swing.*;
import java.util.Map;

@Service
public class GroupMessageServiceImpl extends ServiceImpl<GroupMessageMapper, GroupMessage>  implements GroupMessageService {
    @Autowired
    private GroupMessageMapper groupMessageMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 获取历史群聊消息
     */
    @Override
    public IPage<GroupMessageVO> getHistoryMessages(Long groupId, Long currentUserId, int page, int pageSize) {
        //创建分页对象
        Page<GroupMessage> groupMessagePage = new Page<>(page,pageSize);
        //查询条件
        QueryWrapper<GroupMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("group_id",groupId)
                .orderByDesc("send_time");
        IPage<GroupMessage> rawPage = baseMapper.selectPage(groupMessagePage,queryWrapper);
        // 2. 转换为 VO，并补上发送者头像和昵称
        IPage<GroupMessageVO> result = rawPage.convert(message->{
            GroupMessageVO vo = new GroupMessageVO();

            // 复制所有原有字段
            BeanUtils.copyProperties(message,vo);

            // 关键：查发送者信息（头像 + 昵称）
            User sender = userMapper.selectById(message.getSenderId());
            if (sender != null){
                vo.setSenderNickname(
                        StringUtils.hasText(sender.getNickname())?sender.getNickname(): sender.getUsername()
                );
                vo.setSenderAvatar("http://localhost:8080/file/access/"+sender.getUserPic());
            }else {
                vo.setSenderNickname("已注销用户");
                vo.setSenderAvatar(null); // 前端会显示默认头像
            }
            return vo;
        });
        return result;
    }

}
