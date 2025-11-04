package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("[group]")
@Data
public class Group {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String groupName;
    private Long creatorId;
    private String notice;
    private String avatarUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean isDelete;
}
