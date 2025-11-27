package cn.xysfxy.entity.VO;

import cn.xysfxy.enums.GroupMemberRoleEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
public class GroupDetailVO extends GroupVO{
    private GroupMemberRoleEnum currentUserRole;
    private boolean canEdit;
    private boolean canManageMembers;
    private boolean canDissolve;

    public GroupMemberRoleEnum getCurrentUserRole() {
        return currentUserRole;
    }

    public boolean isCanEdit() {
        return canEdit;
    }

    public boolean isCanManageMembers() {
        return canManageMembers;
    }

    public boolean isCanDissolve() {
        return canDissolve;
    }

}
