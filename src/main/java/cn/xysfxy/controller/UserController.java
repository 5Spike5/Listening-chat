package cn.xysfxy.controller;

import cn.xysfxy.entity.DTO.RegisterDTO;
import cn.xysfxy.entity.DTO.UpdateUserInfoRequestDTO;
import cn.xysfxy.entity.Result;
import cn.xysfxy.entity.User;
import cn.xysfxy.event.UserProfileChangeEvent;
import cn.xysfxy.event.WebEventListener;
import cn.xysfxy.exception.BusinessException;
import cn.xysfxy.services.UserService;
import cn.xysfxy.utils.FileUploadUtil;
import cn.xysfxy.utils.MyUtils;
import cn.xysfxy.utils.RedisCacheUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Type;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private RedisCacheUtil cacheUtil;
    @Value("${file.access.domin:http://localhost:8080}")
    private String serverDomin;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private FileUploadUtil fileUploadUtil;

    @PostMapping("/register")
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
                    .withClaim("id",user.getId().toString())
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

    @GetMapping("/info")
    public Result<User> getUserInfo(){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        String key = "user:info:" + currentUserId;
        User currentUserInfo = cacheUtil.getOrSet(
                key, new TypeReference<User>() {
                    @Override
                    public Type getType() {
                        return super.getType();
                    }
                },
                () -> userService.getById(currentUserId),
                Duration.ofMinutes(120)
        );
        currentUserInfo.setUserPic("http://localhost:8080/file/access/"+currentUserInfo.getUserPic());
        return Result.success(currentUserInfo);
    }

    @GetMapping("/normal/info/{userId}")
    public Result getNormalUserInfo(@PathVariable String userId){
        String key = "normalUser:info:" + userId;
        User userInfo = cacheUtil.getOrSet(
                key,
                new TypeReference<User>() {
                    @Override
                    public Type getType() {
                        return super.getType();
                    }
                },
                ()->userService.getById(Long.valueOf(userId)),
                Duration.ofMinutes(120)
        );
        if (userInfo == null){
            return Result.error("好友不存在");
        }
        userInfo.setUserPic("http://localhost:8080/file/access/"+userInfo.getUserPic());
        return Result.success(userInfo);
    }

    @GetMapping("/info/{friendId}")
    public Result getFriendInfo(@PathVariable String friendId){
        String key = "friend:info:" + friendId;
        User friendInfo = cacheUtil.getOrSet(
                key,
                new TypeReference<User>() {
                    @Override
                    public Type getType() {
                        return super.getType();
                    }
                },
                ()->userService.getById(Long.valueOf(friendId)),
                Duration.ofMinutes(120)
        );
        if (friendInfo == null){
            return Result.error("好友不存在");
        }
        // 在返回前处理头像URL
        if (friendInfo.getUserPic() != null && !friendInfo.getUserPic().startsWith("http")) {
            friendInfo.setUserPic("http://localhost:8080/file/access/" + friendInfo.getUserPic());
        }
        return Result.success(friendInfo);
    }

    /**
     * 用户修改信息API
     */
    @RequestMapping("/update")
    public Result updateUserInfo(@RequestBody @Valid UpdateUserInfoRequestDTO requestDTO){
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        UserProfileChangeEvent event = new UserProfileChangeEvent(String.valueOf(currentUserId));
        UpdateWrapper<User> wrapper = new UpdateWrapper<>();
        wrapper.eq("id",currentUserId);
        //动态判断并设置要更新的字段
        if (StringUtils.hasText(requestDTO.getNickname()))wrapper.set("nickname",requestDTO.getNickname());
        if (StringUtils.hasText(requestDTO.getEmail()))wrapper.set("email",requestDTO.getEmail());
        if (StringUtils.hasText(requestDTO.getGender()))wrapper.set("gender",requestDTO.getGender());
        if (StringUtils.hasText(requestDTO.getSignature()))wrapper.set("signature",requestDTO.getSignature());
        //执行更新
        boolean isUpdated = userService.update(wrapper);
        if(isUpdated){
            //清理redis中旧的数据
            String key = "user:info:" + currentUserId;
            cacheUtil.delete(key);
            // 只有真的有变更才发
            if (!event.getChanges().isEmpty()) {
                messagingTemplate.convertAndSend(
                        "/topic/user-profile",
                        event
                );
            }
        }

        return isUpdated?Result.success("用户更新成功"):Result.error("用户信息更新失败");
    }


    /**
     * 检查用户是否在线
     */
    @GetMapping("/{userId}/online")
    public Result<Boolean> checkOnline(@PathVariable Long userId) {
        boolean isOnline = WebEventListener.isUserOnline(userId);
        return Result.success(isOnline);
    }

    /**
     * 获取所有在线用户ID
     */
    @GetMapping("/onlineUsers")
    public Result<Set<Long>> getOnlineUsers() {
        return Result.success(WebEventListener.getOnlineUserIds());
    }
}
