package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@TableName("[users]")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @NotNull
    @TableId(type = IdType.ASSIGN_ID)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @TableField("username")
    @Pattern(regexp = "\\w{5,16}")
    private String username;

    @TableField("password")
    @JsonIgnore
    @Pattern(regexp = "\\w{5,16}")
    private String password;

    @TableField("nickname")
    @Pattern(regexp = "\\w{2,16}")
    private String nickname;

    @TableField("email")
    @Email
    private String email;

    @TableField("gender")
    private String gender;

    @TableField("signature")
    private String signature;

    @TableField("status")
    private Integer status;

    @TableField("is_online")
    private boolean isOnline;

    @TableField("last_login_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime lastLoginTime;

    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updateTime;

    @TableField("user_pic")
    @URL
    private String userPic;

    @TableField("is_delete")
    @JsonIgnore
    private boolean isDelete;
}
