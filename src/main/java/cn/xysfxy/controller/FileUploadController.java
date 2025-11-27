package cn.xysfxy.controller;

import cn.xysfxy.entity.*;
import cn.xysfxy.entity.VO.FileStorageVO;
import cn.xysfxy.enums.GroupMemberRoleEnum;
import cn.xysfxy.event.UserProfileChangeEvent;
import cn.xysfxy.exception.BusinessException;
import cn.xysfxy.services.FileStorageService;
import cn.xysfxy.services.GroupMemberService;
import cn.xysfxy.services.GroupService;
import cn.xysfxy.services.UserService;
import cn.xysfxy.utils.FileUploadUtil;
import cn.xysfxy.utils.MyUtils;
import cn.xysfxy.utils.RedisCacheUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
@Slf4j
@RestController
@RequestMapping("/file")
public class FileUploadController {
    @Autowired
    private GroupService groupService;
    @Autowired
    private GroupMemberService groupMemberService;
    @Autowired
    private UserService userService;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private FileUploadUtil fileUploadUtil;
    @Value("${file.access.domin:http://localhost:8080}")
    private String serverDomin;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private RedisCacheUtil cacheUtil;
    //允许的扩展名
    private static  final String[] ALLOWED_IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp"};
    private static  final String[] ALLOWED_DOCUMENT_EXTENSIONS = {".pdf", ".doc", ".docx", ".xls", ".xlsx", ".txt"};
    private static  final String[] ALLOWED_VIDEO_EXTENSIONS =  {".mp4", ".avi", ".mov", ".wmv"};


    /**
     * 更新用户头像
     */
    @PostMapping("/avatar/update")
    public Result updateAvatar(@RequestParam("avatar") MultipartFile file,@RequestParam(value = "groupId",required = false) String groupId){//可选参数
        Long currentUserId = MyUtils.getAuthenticatedUserId();
        try {
            //检查文件
            if (file.isEmpty())return Result.error("文件不能为空");
            if (!fileUploadUtil.isFileSupported(file,new String[]{".jpg",".jpeg",".png"}))return Result.error("仅支持 JPG, JPEG, PNG 格式的图片");

            String avatarPath;
            String avatarUrl;

            if (groupId != null && !groupId.trim().isEmpty()){
                //群聊头像更新
                avatarPath = updateGroupAvatar(file,groupId,currentUserId);
            }else {
                //用户头像更新
                avatarPath = updateUserAvatar(file,currentUserId);
            }
            //拼接URL给前端直接使用
            avatarUrl = serverDomin + "/file/access/" + avatarPath;
            return Result.success(avatarUrl);

        }catch (Exception e){
            e.printStackTrace();
            return Result.error("头像更新失败！");
        }
    }
    // ---------------- 通用上传接口（带数据库记录） ---------------- //
    /**
     * 通用聊天文件上传接口
     * 支持图片、视频、文档自动识别
     */
    private Result uploadAndRecord(MultipartFile file, FileUploadUtil.FileType fileType,String[] allowedExtensions){
        try {
            if (file.isEmpty())return Result.error("文件不能为空");
            if (file.getSize() > 50*1024*1024)return Result.error("文件大小不能超过50MB");
            if (!fileUploadUtil.isFileSupported(file,allowedExtensions))return Result.error("不支持的文件类型");
            //上传文件到服务器磁盘
            String filePath = fileUploadUtil.uploadFile(file,fileType);
            String fileUrl = serverDomin + "/file/access/" + filePath;
            //保存文件记录
            Long uploaderId = MyUtils.getAuthenticatedUserId();
            FileStorage fileStorage = new FileStorage();
            fileStorage.setFileName(file.getOriginalFilename());
            fileStorage.setFileUrl(filePath);//存放相对路径
            fileStorage.setFileType(file.getContentType());
            fileStorage.setFileSize(file.getSize());
            fileStorage.setUploaderId(uploaderId);
            fileStorageService.save(fileStorage);
            //构造VO供简短展示
            FileStorageVO fsVO = new FileStorageVO();
            fsVO.setFileId(String.valueOf(fileStorage.getId()));
            fsVO.setFileUrl(serverDomin + "/file/access/" + filePath);
            fsVO.setFileName(fileStorage.getFileName());
            fsVO.setFileType(fileStorage.getFileType());
            fsVO.setFileSize(String.valueOf(fileStorage.getFileSize()));
            fsVO.setUploaderId(String.valueOf(uploaderId));

            return Result.success(fsVO);
        }catch (IOException e){
            return Result.error("上传失败: " + e.getMessage());
        }catch (Exception e){
            return Result.error("服务器错误：" + e.getMessage());
        }
    }



    /**
     * 上传图片
     */
    @PostMapping("/upload/image")
    public Result uploadImage(@RequestParam("file") MultipartFile file){
        return uploadAndRecord(file, FileUploadUtil.FileType.IMAGE,ALLOWED_IMAGE_EXTENSIONS);
    }
    /**
     * 上传文档
     */
    @PostMapping("/upload/document")
    public Result uploadDocument(@RequestParam("file") MultipartFile file) {
        return uploadAndRecord(file, FileUploadUtil.FileType.DOCUMENT, ALLOWED_DOCUMENT_EXTENSIONS);
    }
    /**
     * 上传视频
     */
    @PostMapping("/upload/video")
    public Result uploadVideo(@RequestParam("file") MultipartFile file) {
        return uploadAndRecord(file, FileUploadUtil.FileType.VIDEO, ALLOWED_VIDEO_EXTENSIONS);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    public Result deleteFile(@RequestParam String filePath){
        try{
            boolean deleted = fileUploadUtil.deleteFile(filePath);
            if (deleted)return Result.success("删除成功");
            else return Result.error("文件不存在或删除失败");
        }catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }
    // ---------------- 文件访问接口 ---------------- //
    /**
     * 文件访问接口（用于内网穿透后的文件访问）
     * 访问示例: http://localhost:8080/access/avatar/2023/10/15/abc123.jpg
     */
    @CrossOrigin(origins = "*")  // 开发时允许所有来源，上线改成你的前端域名
    @GetMapping("/access/{fileType}/{year}/{month}/{day}/{filename:.+}")
    public ResponseEntity<byte[]> accessFile(
            @PathVariable String fileType,
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename){
        try {
            String relativePath = fileType + "/" + year + "/" + month +"/"+day+"/"+filename;
            String fullPath = fileUploadUtil.getFullPath(relativePath);

            Path path = Paths.get(fullPath);
            byte[] fileBytes = Files.readAllBytes(path);

            //根据文件类型设置Content—Type
            String contentType = Files.probeContentType(path);
            if (contentType ==null)contentType="application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(fileBytes);
        }catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    private String updateUserAvatar(MultipartFile file,Long currentUserId) throws Exception{
        //1.先找到之前的文件
        User user = userService.getById(currentUserId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getUserPic() != null){
            //删除当前头像文件
            boolean deleted = fileUploadUtil.deleteFile(user.getUserPic());
            if (!deleted)System.out.println("旧头像删除失败（文件不存在或无法访问）");
        }
        //2.上传头像文件
        String avatarPath = fileUploadUtil.uploadFile(file, FileUploadUtil.FileType.AVATAR);
        //3.更新用户头像路径
        user.setUserPic(avatarPath);
        //4.清理缓存（重要！）
        // 清理所有相关的缓存
        String[] cacheKeys = {
                "user:info:" + currentUserId,
                "friend:info:" + currentUserId,  // 清理自己作为好友的缓存
                // 如果有其他缓存键也一并清理
        };
        for (String key : cacheKeys) {
            cacheUtil.delete(key);
            System.out.println("清理缓存: " + key);
        }
        boolean updated = userService.updateById(user);
        if (!updated)throw new BusinessException("头像更新失败");
        //推送用户资料变更事件
        UserProfileChangeEvent event = new UserProfileChangeEvent(String.valueOf(currentUserId)).addChange("userPic",serverDomin+"/file/access/"+avatarPath);
        messagingTemplate.convertAndSend("/topic/user-profile",event);
        return avatarPath;
    }

    //群聊头像更新逻辑
    private String updateGroupAvatar(MultipartFile file,String groupId,Long currentUserId)throws Exception{
        //验证用户是否有权限
        GroupMember member = groupMemberService.getOne(new QueryWrapper<GroupMember>()
                .eq("group_id",groupId)
                .eq("user_id",currentUserId)
                .eq("is_delete",false)
        );
        if (member == null){
            throw new BusinessException("您不在该群聊中");
        }
        if (!member.getRole().equals(GroupMemberRoleEnum.owner.getRole()) && !member.getRole().equals(GroupMemberRoleEnum.admin.getRole())){
            throw new BusinessException("只有群主和管理员可以修改群头像");
        }
        //获取群信息
        Group group = groupService.getById(groupId);
        if (group == null || group.getIsDelete()) {
            throw new BusinessException("群聊不存在");
        }
        //删除旧头像
        if (group.getAvatarUrl() != null){
            boolean deleted = fileUploadUtil.deleteFile(group.getAvatarUrl());
            if (!deleted) log.error("旧群头像删除失败");
        }
        //上传新头像
        String avatarPath = fileUploadUtil.uploadFile(file, FileUploadUtil.FileType.AVATAR);

        //更新群头像路径
        group.setAvatarUrl(avatarPath);
        boolean updated = groupService.updateById(group);
        if (!updated) throw new BusinessException("群头像更新失败");

        return avatarPath;
    }

}
