package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class RemoveGroupMemberRequestDTO {
    @NotEmpty(message = "群ID不能为空")
    private String groupId;

    @NotEmpty(message = "要移除的用户ID不能为空")
    private String targetUserId;
}
