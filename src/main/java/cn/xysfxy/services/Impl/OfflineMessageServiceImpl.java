package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.GroupMessage;
import cn.xysfxy.POJO.OfflineMessage;
import cn.xysfxy.mapper.GroupMessageMapper;
import cn.xysfxy.mapper.OfflineMessageMapper;
import cn.xysfxy.services.GroupMessageService;
import cn.xysfxy.services.OfflineMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
 public class OfflineMessageServiceImpl extends ServiceImpl<OfflineMessageMapper, OfflineMessage>  implements OfflineMessageService {
    @Autowired
    private OfflineMessageMapper offlineMessageMapper;
    @Override
    public void saveOfflineMessage(Long receiverId, String msgType, Long senderId, String content) {
        OfflineMessage offlineMessage = new OfflineMessage();
        offlineMessage.setReceiverId(receiverId);
        offlineMessage.setMessageType(msgType);
        offlineMessage.setRelatedId(senderId);
        offlineMessage.setContent(content);
        offlineMessage.setCreateTime(LocalDateTime.now());
        offlineMessageMapper.insert(offlineMessage);
    }

    @Override
    public List<OfflineMessage> getOfflineMessage(Long receiverId) {
        return lambdaQuery()
                .eq(OfflineMessage::getReceiverId,receiverId)
                .list();
    }

}
