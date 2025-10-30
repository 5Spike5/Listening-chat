package cn.xysfxy.enums;

public enum GroupMemberRoleEnum {
    OWNER("owner"),// 群主
    ADMIN("admin"),// 管理员
    MEMBER("member");// 普通成员

    private final String role;

    GroupMemberRoleEnum(String role) {
        this.role = role;
    }
    public String getRole(){
        return role;
    }
}
