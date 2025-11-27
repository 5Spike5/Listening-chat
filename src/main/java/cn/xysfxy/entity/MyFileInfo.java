package cn.xysfxy.entity;

import lombok.Data;

@Data
public class MyFileInfo {
    private String fileUrl;    // 完整 URL：http://localhost:8080/file/access/...
    private String fileName;
    private String fileSize;   // 你之前用的 String，就保持一致
}
