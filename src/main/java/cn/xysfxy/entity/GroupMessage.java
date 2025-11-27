package cn.xysfxy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import java.time.LocalDateTime;
@TableName("group_message")
@Data
public class GroupMessage {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String groupId;
    private String senderId;
    private String msgType;
    private String content;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;
    // ======== 关键：前端只看到这个完整的 fileInfo 对象 ========
    @JsonGetter("fileInfo")//要把 PrivateMessage 对象转成 JSON 发给前端时，会自动调用所有带 @JsonGetter 的方法
    public MyFileInfo getFileInfo() {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return null;
        }
        MyFileInfo info = new MyFileInfo();
        info.setFileUrl("http://localhost:8080/file/access/" + fileUrl);
        info.setFileName(fileName);
        info.setFileSize(String.valueOf(fileSize));
        return info;
    }

    // 接收 WebSocket 发来的完整 URL 时，反向提取相对路径存库
    @JsonSetter("fileInfo")
    public void setFileInfo(MyFileInfo fileInfo) {
        if (fileInfo != null) {
            this.fileUrl = extractRelativePath(fileInfo.getFileUrl());
            this.fileName = fileInfo.getFileName();
            this.fileSize = Long.valueOf(fileInfo.getFileSize());
        }
    }
    // 从完整 URL 提取相对路径，兼容以后域名换掉的情况
    private String extractRelativePath(String fullUrl) {
        if (fullUrl == null) return null;
        String prefix = "http://localhost:8080/file/access/";
        if (fullUrl.startsWith(prefix)) {
            return fullUrl.substring(prefix.length());
        }
        // 万一以后换了域名，再加几个判断，或者改成配置注入
        return fullUrl.contains("/file/access/")
                ? fullUrl.substring(fullUrl.indexOf("/file/access/") + 13)
                : fullUrl;
    }
}