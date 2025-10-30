package cn.xysfxy.mapper;

import cn.xysfxy.entity.PrivateMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {
    /**
     * 查询两个用户之间的历史消息
     */
//    @Select("SELECT * FROM private_message " +
//            "WHERE ((sender_id = #{userId1} AND receiver_id = #{userId2}) " +
//            "OR (sender_id = #{userId2} AND receiver_id = #{userId1})) " +
//            "ORDER BY send_time DESC " +
//            "LIMIT #{limit}")
//    List<PrivateMessage> selectHistoryMessages(Long currentUserId, String friendId, int limit);
//    /**
//     * 查询用户最近N天的所有消息
//     */
//    @Select("SELECT * FROM private_message " +
//            "WHERE (sender_id = #{userId} OR receiver_id = #{userId}) " +
//            "AND send_time >= DATEADD(day, -#{days}, GETDATE()) " +
//            "ORDER BY send_time DESC")
//    List<PrivateMessage> selectRecentMessages(Long currentUserId, int days);
}
