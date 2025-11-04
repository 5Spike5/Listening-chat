package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserInfoRequestDTO {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "不规范的邮箱格式")
    private String email;
    @NotBlank(message = "性别不能为空")
    private String gender;
    @Size(max = 50, message = "个人简介长度不能超过50个字符")
    private String  signature;
}
