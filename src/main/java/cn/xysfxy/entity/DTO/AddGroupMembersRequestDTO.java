package cn.xysfxy.entity.DTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddGroupMembersRequestDTO {
    @NotEmpty(message = "群ID不能为空")
    private String groupId;

    @NotEmpty(message = "用户列表不能为空")
    private List<String> userIds;
}
