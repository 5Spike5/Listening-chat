package cn.xysfxy.entity.DTO;

import cn.xysfxy.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data

public class FriendListDTO {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long friendId;     // 好友ID
    private String username;   // 好友用户名
    private String nickname;   // 好友昵称
    private String userPic;    // 好友头像
    private String remark;     // 备注
    private Boolean isOnline;  // 是否在线

    public FriendListDTO(){}
    public FriendListDTO(User receiver) {
        friendId = receiver.getId();
        username = receiver.getUsername();
        nickname = receiver.getNickname();
        userPic = receiver.getUserPic();
        remark = null;
        isOnline = receiver.isOnline();
    }
}
