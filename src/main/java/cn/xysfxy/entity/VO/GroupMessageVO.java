package cn.xysfxy.entity.VO;

import cn.xysfxy.entity.MyFileInfo;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class GroupMessageVO {
    private String id;
    private String groupId;
    private String senderId;
    private String senderNickname;   // 新增
    private String senderAvatar;     // 新增（完整 URL！）
    private String msgType;
    private String content;
    private MyFileInfo fileInfo;     // 你已经有的
    private LocalDateTime sendTime;
}
