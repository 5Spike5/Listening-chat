package cn.xysfxy.entity.VO;

import lombok.Data;

@Data
public class FileStorageVO {
    String fileId;
    String fileUrl;
    String fileName;
    String fileType;
    String fileSize;
    String uploaderId;
}
