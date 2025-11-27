package cn.xysfxy.utils;

import cn.xysfxy.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUploadUtil {
    @Value("${file.upload.base-dir:E:/myserver/upload}")
    private String baseDir;

    //文件类型分类
    public enum FileType{
        AVATAR("avatar"),       // 头像
        DOCUMENT("document"),   // 文档
        IMAGE("image"),         // 图片
        VIDEO("video"),         // 视频
        TEMP("temp");           // 临时文件

        private final String path;

        FileType(String path){
            this.path = path;
        }

        public String getPath(){
            return path;
        }
    }

    /**
     * 上传文件
     * @param file 文件对象
     * @param fileType 文件类型
     * @return 文件访问路径
     */
    public String uploadFile(MultipartFile file,FileType fileType) throws IOException{
        //检查文件是否为空
        if (file.isEmpty()){
            throw  new IllegalArgumentException("文件不能为空");
        }

        //创建目录
        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String uploadDir = baseDir + "/" + fileType.getPath() + "/" + datePath +"/";
        File dir = new File(uploadDir);
        if (!dir.exists()){
            dir.mkdirs();
        }

        //生成唯一文件名(举例===cat.png)
        String originalFilename = file.getOriginalFilename();//cat.png
        String fileExtension = getFileExtension(originalFilename);//.png
        String filename = UUID.randomUUID().toString() + fileExtension;//b4d2f0e1-92e4-44a2-bb25-5aa8143fd4c8.png防止重名

        //保存文件
        Path filePath = Paths.get(uploadDir + filename);
        Files.copy(file.getInputStream(),filePath);

        //返回相对路径，便于前端访问
        return  fileType.getPath() + "/" + datePath + "/" + filename;
    }


    /**
     * 获取文件扩展名
     */
    public String getFileExtension(String filename){
        if (filename == null || filename.lastIndexOf(".") == -1){
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String filePath){
        if (filePath == null || filePath.isEmpty()){
            return false;
        }

        File file = new File(baseDir + "/" + filePath);
        if (file.exists()){
            return file.delete();
        }
        return false;
    }

    /**
     * 获取文件完整路径
     */
    public String getFullPath(String relativePath){
        return baseDir + "/" + relativePath;
    }

    /**
     * 检查文件是否支持
     */
    public boolean isFileSupported(MultipartFile file,String[] allowedExtensions){
        String filename = file.getOriginalFilename();
        if (filename == null)return false;

        String extension = getFileExtension(filename).toLowerCase();
        for (String allowedExt : allowedExtensions){
            if (allowedExt.toLowerCase().equals(extension)){
                return true;
            }
        }
        return false;
    }
}
