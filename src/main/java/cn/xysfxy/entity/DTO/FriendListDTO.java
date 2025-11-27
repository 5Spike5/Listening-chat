package cn.xysfxy.entity.DTO;

import cn.xysfxy.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
    /**
     * 重写getUserPic方法，返回完整URL
     */
    public String getUserPic() {
        if (userPic == null || userPic.trim().isEmpty()) {
            return "http://localhost:8080/file/access/avatar/default-avatar.png";
        }
        // 如果已经是完整URL，直接返回
        if (userPic.startsWith("http")) {
            return userPic;
        }
        // 如果是相对路径，拼接完整URL
        return "http://localhost:8080/file/access/" + userPic;
    }
}
