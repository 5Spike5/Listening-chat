package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateGroupRequestDTO {
    @NotEmpty(message = "群名称不能为空")
    @Size(min = 1,max = 20,message = "群名称长度必须在1-20个字符之间")
    private String groupName;

    @NotEmpty(message = "群成员不能为空")
    @Size(min = 1,message = "群聊至少需要2个成员")
    private List<String> memberIds;

    /**
     * 群公告
     */
    @Size(max = 500, message = "群公告长度不能超过500个字符")
    private String notice;

    /**
     * 群头像URL
     */
    private String avatarUrl;
}
