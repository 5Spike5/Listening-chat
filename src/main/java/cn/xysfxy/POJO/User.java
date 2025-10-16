package cn.xysfxy.POJO;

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
    private Integer id;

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

    @TableField("user_type")
    private String userType;

    @TableField("email")
    @Email
    private String email;

    @TableField("register_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime registerTime;

    @TableField("user_pic")
    @URL
    private String userPic;

    @TableField("is_deleted")
    private boolean isDeleted;
}
