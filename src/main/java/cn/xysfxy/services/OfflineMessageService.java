package cn.xysfxy.services;

import cn.xysfxy.POJO.Friend;
import cn.xysfxy.POJO.OfflineMessage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface OfflineMessageService extends IService<OfflineMessage> {
    void saveOfflineMessage(Long receiverId, String msgType, Long senderId, String content);

    List<OfflineMessage> getOfflineMessage(Long receiverId);
}
