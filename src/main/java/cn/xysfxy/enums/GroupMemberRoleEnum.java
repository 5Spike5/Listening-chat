package cn.xysfxy.enums;

public enum GroupMemberRoleEnum {
    owner("owner"),// 群主
    admin("admin"),// 管理员
    member("member");// 普通成员

    private final String role;

    GroupMemberRoleEnum(String role) {
        this.role = role;
    }
    public String getRole(){
        return role;
    }
}
