package cn.xysfxy.controller;

import cn.xysfxy.services.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/group")
public class GroupController {
    @Autowired
    private GroupService groupService;

    /**
     * TODO 创建群聊
     */
//    @PostMapping("/create")


    /**
     * 解散群聊
     */
//    @PostMapping("/dissolve/{groupId}")


    /**
     * TODO 获取我的群聊列表
     */
//    @GetMapping("/my")



//    Settings=================================Settings

    /**
     * TODO 更新群公告
     */
//    @PostMapping("/settings/notice")



    /**
     * TODO 更新群头像
     */
//    @PostMapping("/settings/avatar")
}
