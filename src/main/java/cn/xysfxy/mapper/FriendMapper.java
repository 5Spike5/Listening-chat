package cn.xysfxy.mapper;

import cn.xysfxy.entity.DTO.FriendListDTO;
import cn.xysfxy.entity.DTO.FriendRequestDTO;
import cn.xysfxy.entity.Friend;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {
    @Select("""
        SELECT
            u.id AS friendId,
            u.username,
            u.nickname,
            u.user_pic AS userPic,
            f.remark,
            u.is_online AS isOnline
        FROM friend f
        JOIN users u ON f.friend_id = u.id
        WHERE f.user_id = #{userId}
          AND f.status = 1
          AND f.is_delete = 0
    """)
    List<FriendListDTO> getFriendsListByUserId(Long userId);

    // 查询当前用户收到的好友请求
    @Select("""
    SELECT
        fr.id,
        fr.sender_id AS senderId,
        u.username AS senderUsername,   -- 用户名
        u.nickname AS senderNickname,   -- 昵称
        u.user_pic AS senderAvatar,     -- 头像
        fr.message,
        fr.status,
        fr.create_time AS createTime,
        fr.handle_time AS handleTime    -- 处理时间
    FROM friend_request fr
    JOIN users u ON fr.sender_id = u.id
    WHERE fr.receiver_id = #{id}
    ORDER BY fr.create_time DESC
""")
    List<FriendRequestDTO> getReceivedRequests(Long id);
}
