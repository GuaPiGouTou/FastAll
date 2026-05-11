package org.example.ecmo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppCreateVO {
    private Long appId;
    private String appKey;
    private String appSecret;   // 原始密钥，仅创建时返回一次
}
