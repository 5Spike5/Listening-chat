package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.PrivateMessage;
import cn.xysfxy.mapper.PrivateMessageMapper;
import cn.xysfxy.services.PrivateMessageService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage>  implements PrivateMessageService {
    @Autowired
    private PrivateMessageMapper privateMessageMapper;
    /**
     * 获取两个用户之间的历史消息
     */
//    @Override
//    public List<PrivateMessage> getHistoryMessages(Long currentUserId, String friendId, int limit) {
//        QueryWrapper<PrivateMessage> wrapper = new QueryWrapper<>();
//        wrapper.and(w -> w
//                .eq("sender_id", currentUserId).eq("receiver_id", friendId)
//                .or()
//                .eq("sender_id", friendId).eq("receiver_id", currentUserId)
//        ).orderByDesc("send_time")
//                .last("TOP "+limit);
//
//        // 使用 MyBatis-Plus 的 lambda 查询，限制条数
//        return privateMessageMapper.selectList(wrapper);
//    }

    @Override
    public IPage<PrivateMessage> getHistoryMessages(Long currentUserId, String friendId, int page,int pageSize) {
        QueryWrapper<PrivateMessage> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w
                .eq("sender_id", currentUserId).eq("receiver_id", friendId)
                .or()
                .eq("sender_id", friendId).eq("receiver_id", currentUserId)
        ).orderByDesc("send_time"); // 从最新往旧排
        // page 第几页（从 1 开始），size 每页多少条
        Page<PrivateMessage> p = new Page<>(page,pageSize);
        return privateMessageMapper.selectPage(p,wrapper);
    }

    /**
     * 获取用户与所有联系人的最新消息
     */
    @Override
    public List<PrivateMessage> getRecentMessages(Long currentUserId, int days) {
        QueryWrapper<PrivateMessage> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w.eq("sender_id", currentUserId).or().eq("receiver_id", currentUserId))
                .ge("send_time", LocalDateTime.now().minusDays(days))
                .orderByDesc("send_time");
        return privateMessageMapper.selectList(wrapper);
    }

    /**
     * 获取每个联系人的未读消息数量
     * SELECT sender_id AS friendId, COUNT(*) AS count
     * FROM private_message
     * WHERE receiver_id = #{currentUserId} AND is_read = 0
     * GROUP BY sender_id
     */
    @Override
    public Map<String, Long> getUnreadCountByUserId(Long currentUserId) {
        List<Map<String,Object>> list = baseMapper.selectMaps(
                new QueryWrapper<PrivateMessage>()
                        .eq("receiver_id",currentUserId) // WHERE receiver_id = #{currentUserId}
                        .eq("is_read",0)            // AND is_read = 0
                        .select("sender_id AS friendId","COUNT(*) AS count")// SELECT 字段
                        .groupBy("sender_id"));         // GROUP BY 分组
        return list.stream().collect(Collectors.toMap(
                item -> String.valueOf(item.get("friendId")) ,
                item -> ((Number) item.get("count")).longValue()
        ));
    }

    /**
     * 将与某个联系人的消息标记为已读
     * UPDATE private_message
     * SET is_read = 1
     * WHERE sender_id = #{friendId}
     *   AND receiver_id = #{currentUserId}
     *   AND is_read = 0;
     */
    @Override
    public void markMessagesAsRead(Long currentUserId, Long friendId) {
        UpdateWrapper<PrivateMessage> updateWrapper =new UpdateWrapper<>();
        updateWrapper.eq("sender_id",friendId)
                .eq("receiver_id",currentUserId)
                .eq("is_read",0)
                .set("is_read",1);                       // 设置为已读
        baseMapper.update(null,updateWrapper);
    }
}
