package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
@TableName("group_member")
@Data
public class GroupMember {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long groupId;
    private Long userId;
    private String role;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime joinTime;
    private Boolean isMute;
    private Boolean isDelete;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime lastReadTime;
}