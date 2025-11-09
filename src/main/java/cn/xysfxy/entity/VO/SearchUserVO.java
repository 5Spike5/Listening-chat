package cn.xysfxy.entity.VO;

import lombok.Data;

@Data
public class SearchUserVO {
    private String id;
    private String username;
    private String nickname;
    private String gender;
    private String email;
    private String avatar;
    private Boolean isOnline;//暂未实现
    private Boolean isFriend;//是否已经是好友
}
