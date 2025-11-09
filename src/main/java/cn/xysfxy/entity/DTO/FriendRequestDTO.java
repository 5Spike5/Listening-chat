package cn.xysfxy.entity.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendRequestDTO {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private String id;              // 好友请求id
    private String senderId;        // 申请人id
    private String senderUsername;// 申请人用户名
    private String senderNickname;// 申请人昵称
    private String senderAvatar;  // 申请人头像
    private String message;       // 附言
    private Integer status;       // 状态
    private LocalDateTime createTime; // 申请时间
    private LocalDateTime handleTime;//处理时间
}
