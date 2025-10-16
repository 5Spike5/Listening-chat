package cn.xysfxy.services.Impl;

import cn.xysfxy.POJO.DTO.RegisterDTO;
import cn.xysfxy.POJO.User;
import cn.xysfxy.mapper.UserMapper;
import cn.xysfxy.services.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public void register(RegisterDTO registerDTO) {
        //加盐
        String encryptedPwd = DigestUtils.md5DigestAsHex(registerDTO.getPassword().getBytes());
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(encryptedPwd);
        user.setNickname(registerDTO.getNickname());
        user.setEmail(registerDTO.getEmail());
        user.setUserType("user");
        user.setRegisterTime(LocalDateTime.now());
        userMapper.insert(user);
    }
}
