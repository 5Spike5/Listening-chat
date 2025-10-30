package cn.xysfxy.services;

import cn.xysfxy.entity.DTO.RegisterDTO;
import cn.xysfxy.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    void register(RegisterDTO registerDTO);
}
