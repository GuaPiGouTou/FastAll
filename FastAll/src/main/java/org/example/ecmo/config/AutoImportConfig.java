package org.example.ecmo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "auto-import")
public class AutoImportConfig {

    /**
     * 要扫描的目录路径
     */
    private String directoryPath;
    /**
     * 文件名白名单
     */
    private List<String> whitelist;
    /**
     * 读取文件的最大行数限制
     */
    private int maxLines;
}
