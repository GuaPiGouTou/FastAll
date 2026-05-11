package org.example.ecmo.dto;

import lombok.Data;

import java.io.File;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
public class FileItemVO {
    private String fileName;       // 文件名
    private String filePath;       // 绝对路径
    private Long fileSize;         // 字节数
    private String fileExt;        // 扩展名（如 xlsx）
    private String readableSize;   // 可读大小（如 "1.2 MB"）
    private LocalDateTime lastModified; // 最后修改时间

    // 可选的格式化时间字符串
    public String getLastModifiedStr() {
        return lastModified != null ?
                lastModified.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "";
    }

    // 方便与实体互转的静态方法
    public static FileItemVO fromFile(File file) {
        FileItemVO vo = new FileItemVO();
        vo.setFileName(file.getName());
        vo.setFilePath(file.getAbsolutePath());
        vo.setFileSize(file.length());

        String name = file.getName();
        int dot = name.lastIndexOf('.');
        vo.setFileExt(dot > 0 ? name.substring(dot + 1).toLowerCase() : "");

        vo.setLastModified(LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(file.lastModified()),
                ZoneId.systemDefault()
        ));

        // 可读大小
        long size = file.length();
        if (size < 1024) vo.setReadableSize(size + " B");
        else {
            int unit = 1024;
            int exp = (int) (Math.log(size) / Math.log(unit));
            char pre = "KMGTPE".charAt(exp - 1);
            vo.setReadableSize(String.format("%.1f %sB", size / Math.pow(unit, exp), pre));
        }
        return vo;
    }
}