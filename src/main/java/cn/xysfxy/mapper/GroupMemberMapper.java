package cn.xysfxy.mapper;

import cn.xysfxy.entity.GroupMember;
import cn.xysfxy.entity.VO.AvailableFriends;
import cn.xysfxy.entity.VO.GroupMemberVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {

    /**
     * 查询某个用户在各群中的未读消息数
     * 返回结果示例：
     * [
     *   {"groupId": 1, "unreadCount": 5},
     *   {"groupId": 2, "unreadCount": 0}
     * ]
     */
    @Select("""
        SELECT
            gm.group_id AS groupId,
            COUNT(CASE
                WHEN gm.user_id = #{userId}
                     AND gmsg.sender_id != #{userId}
                     AND gmsg.send_time > ISNULL(gm.last_read_time, gm.join_time)
                THEN 1
                ELSE NULL
            END) AS unreadCount
        FROM group_member gm
        LEFT JOIN group_message gmsg
            ON gmsg.group_id = gm.group_id
        WHERE gm.user_id = #{userId}
        GROUP BY gm.group_id
    """)
    List<Map<String, Long>> selectGroupUnreadCounts(Long currentUserId);

    @Select("""
        SELECT gm.id, gm.group_id AS groupId, gm.user_id AS userId, gm.role, gm.join_time AS joinTime,
               u.nickname, u.user_pic AS userPic
        FROM group_member gm
        INNER JOIN users u ON gm.user_id = u.id
        WHERE gm.group_id = #{groupId}
          AND gm.is_delete = 0
          AND u.is_delete = 0
        ORDER BY
          CASE gm.role
             WHEN 'owner' THEN 1
             WHEN 'admin' THEN 2
             ELSE 3
          END,
          gm.join_time
        """)
    List<GroupMemberVO> selectMembersWithUserInfo(Long groupId);

    @Update("""
    UPDATE group_member
    SET last_read_time = #{time}
    WHERE user_id = #{userId} AND group_id = #{groupId}
""")
    void updateLastReadTime(Long userId, Long groupId, LocalDateTime time);


    @Select("""
    SELECT DISTINCT
        u.id,
        u.username,
        u.nickname,
        u.user_pic AS avatar
    FROM friend f
    INNER JOIN users u ON u.id = CASE
        WHEN f.user_id = #{currentUserId} THEN f.friend_id
        WHEN f.friend_id = #{currentUserId} THEN f.user_id
    END
    WHERE (f.user_id = #{currentUserId} OR f.friend_id = #{currentUserId})
      AND u.is_delete = 0
      AND u.id != #{currentUserId}  -- 排除自己
      AND u.id NOT IN (
        SELECT gm.user_id 
        FROM group_member gm 
        WHERE gm.group_id = #{groupId} 
          AND gm.is_delete = 0   -- 只排除真实在群的成员
      )
    ORDER BY u.nickname, u.username
    """)
    List<AvailableFriends> getAvailableFriends(@Param("currentUserId") Long currentUserId,
                                               @Param("groupId") Long groupId);
}
