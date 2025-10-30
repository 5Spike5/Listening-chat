package cn.xysfxy.services;

import cn.xysfxy.entity.PrivateMessage;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface PrivateMessageService extends IService<PrivateMessage> {
    IPage<PrivateMessage> getHistoryMessages(Long currentUserId, String friendId, int page,int pageSize);

    List<PrivateMessage> getRecentMessages(Long currentUSerId, int days);

    Map<String, Long> getUnreadCountByUserId(Long currentUserId);

    void markMessagesAsRead(Long currentUserId, Long friendId);
}
