package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateGroupNameRequestDTO {
    @NotBlank(message = "群名称不能为空")
    @Size(min = 1, max = 20, message = "群名称长度必须在1-20个字符之间")
    private String groupName;
}
