package cn.xysfxy.utils;

import cn.xysfxy.entity.User;
import cn.xysfxy.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Map;

public class MyUtils {
    //通用方法：广播用户信息变更

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private UserService userService;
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
