package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateNoticeRequestDTO {
    @NotBlank(message = "公告内容不能为空")
    private String notice;
}
