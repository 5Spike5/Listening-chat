package cn.xysfxy.mapper;

import cn.xysfxy.entity.Group;
import cn.xysfxy.entity.VO.GroupVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GroupMapper extends BaseMapper<Group> {
    /**
     * 查询我加入或创建的所有群聊
     */
    @Select("""
        SELECT g.id, g.group_name, g.creator_id, g.notice, g.avatar_url,
               g.create_time, g.update_time
        FROM [group] g
        INNER JOIN group_member gm ON g.id = gm.group_id
        WHERE gm.user_id = #{userId} AND gm.is_delete = 0 AND g.is_delete = 0
        ORDER BY g.update_time DESC
    """)
    List<GroupVO> getMyGroups(@Param("userId")Long currentUserId);
}
