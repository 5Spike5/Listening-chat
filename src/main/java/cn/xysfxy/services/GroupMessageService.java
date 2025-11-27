package cn.xysfxy.services;

import cn.xysfxy.entity.GroupMessage;
import cn.xysfxy.entity.VO.GroupMessageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface GroupMessageService extends IService<GroupMessage> {
    IPage<GroupMessageVO> getHistoryMessages(Long groupId, Long currentUserId, int page, int pageSize);

}
