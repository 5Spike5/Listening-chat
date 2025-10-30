package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
@TableName("group_message")
@Data
public class GroupMessage {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long groupId;
    private Long senderId;
    private String msgType;
    private String content;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private LocalDateTime sendTime;
}