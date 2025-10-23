package cn.xysfxy.POJO.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendListDTO {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long friendId;     // 好友ID
    private String username;   // 好友用户名
    private String nickname;   // 好友昵称
    private String userPic;    // 好友头像
    private String remark;     // 备注
    private Boolean isOnline;  // 是否在线
}
