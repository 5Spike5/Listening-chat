package cn.xysfxy.principal;

import lombok.Getter;

import java.security.Principal;

public class SimpleStompPrincipal implements Principal {
    private final String name;
    @Getter
    private final Long userId;
    public SimpleStompPrincipal(String name, Long userId) {
        this.name = name;
        this.userId = userId;
    }

    @Override
    public String getName() {
        return name;
    }
}
