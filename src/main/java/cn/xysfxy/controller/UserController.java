package cn.xysfxy.controller;

import cn.xysfxy.POJO.DTO.RegisterDTO;
import cn.xysfxy.POJO.Result;
import cn.xysfxy.POJO.User;
import cn.xysfxy.services.UserService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;


    @Autowired
    private StringRedisTemplate redisTemplate;


    @PostMapping("register")
    public Result Register(RegisterDTO registerDTO){
        System.out.println(registerDTO.toString());
        // 1. 检查用户名是否已注册
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername,registerDTO.getUsername()));
        if (user != null){
            System.out.println(user);
            return Result.error("用户名已被注册");
        }
        // 2. 检查邮箱是否已注册
        if (StringUtils.hasText(registerDTO.getEmail())){
            User usedEmail = userService.getOne(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail,registerDTO.getEmail()));
            if (usedEmail != null)
                return Result.error("该邮箱已被注册");
        }
        userService.register(registerDTO);
        return Result.success();
    }

    @PostMapping("/login")
    public Result Login(String username,String password){
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername,username));
        if (user == null){
            return Result.error("用户不存在");
        }
        System.out.println(user.toString());
        //如果用户存在则比对密码
        if (DigestUtils.md5DigestAsHex(password.getBytes()).equals(user.getPassword())){
            //获取时间戳
            Instant now = Instant.now();
            //增加一天
            Instant oneDayLater = now.plus(1, ChronoUnit.DAYS);
            //将Instant转为Date类
            Date expireAt = Date.from(oneDayLater);
            //若登陆成功，将JWT令牌存储到redis里面
            String token = JWT.create()
                    .withClaim("id",user.getId())
                    .withClaim("username",user.getUsername())
                    .withClaim("nickname",user.getNickname())
                    .withClaim("userPic",user.getUserPic())
                    .withExpiresAt(expireAt)
                    .sign(Algorithm.HMAC256("Spike"));

            //存储到redis中
            ValueOperations<String, String> operations = redisTemplate.opsForValue();
            operations.set(token,token,1, TimeUnit.DAYS);
            return Result.success(token);
        }
        return Result.error("密码错误");
    }

}
