package cn.xysfxy.entity.VO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupVO {
    private String id;//群ID
    private String groupName;
    private String creatorId;
    private String notice;
    private String avatarUrl;
    private Integer memberCount;
    private LocalDateTime createTime;
    private Boolean isMute;
}
