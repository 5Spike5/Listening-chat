package cn.xysfxy.services.Impl;

import cn.xysfxy.entity.FileStorage;
import cn.xysfxy.mapper.FileStorageMapper;
import cn.xysfxy.services.FileStorageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class FileStorageServiceImpl extends ServiceImpl<FileStorageMapper, FileStorage>  implements FileStorageService {
}
