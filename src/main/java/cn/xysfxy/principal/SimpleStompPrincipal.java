package cn.xysfxy.principal;


import java.security.Principal;

public class SimpleStompPrincipal implements Principal {
    private final String name;//唯一表示用户ID，采用数据库ID
    public SimpleStompPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
