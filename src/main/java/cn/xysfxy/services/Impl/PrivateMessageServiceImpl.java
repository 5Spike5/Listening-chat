package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.OfflineMessage;
import cn.xysfxy.POJO.PrivateMessage;
import cn.xysfxy.mapper.OfflineMessageMapper;
import cn.xysfxy.mapper.PrivateMessageMapper;
import cn.xysfxy.services.OfflineMessageService;
import cn.xysfxy.services.PrivateMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage>  implements PrivateMessageService {
}
