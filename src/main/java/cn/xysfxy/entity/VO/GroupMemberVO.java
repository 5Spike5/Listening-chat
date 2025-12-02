package cn.xysfxy.entity.VO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 返回前端展示信息类
 */
@Data
public class GroupMemberVO {
    private String id;//唯一标识一条「群成员关系」
    private String groupId;
    private String userId;
    private String role;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime joinTime;
    private String nickname;
    private String userPic;
    private String username;
}
