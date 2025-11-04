package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
@TableName("group_message")
@Data
public class GroupMessage {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String groupId;
    private String senderId;
    private String msgType;
    private String content;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;
}