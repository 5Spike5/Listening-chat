package cn.xysfxy.services;

import cn.xysfxy.POJO.DTO.RegisterDTO;
import cn.xysfxy.POJO.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    void register(RegisterDTO registerDTO);
}
