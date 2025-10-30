package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("offline_message")
@Data
public class OfflineMessage {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long receiverId;
    private String messageType;
    private Long relatedId;
    private String content;
    private LocalDateTime createTime;
}