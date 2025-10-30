package cn.xysfxy.utils;

import java.util.Map;

public class MyUtils {
    /**
     * 获取当前登录用户的信息
     * @return 当前用户信息
     */
    public static Long getAuthenticatedUserId(){
        Map<String, Object> userData = ThreadLocalUtils.get();
        System.out.println(userData.get("id"));
        return Long.parseLong(userData.get("id").toString());
    }

    public static String getAuthenticatedUsername(){
        Map<String, Object> userData = ThreadLocalUtils.get();
        System.out.println(userData.get("username"));
        return (String) userData.get("username");
    }
}
