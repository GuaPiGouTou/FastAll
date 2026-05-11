package org.example.ecmo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class AppTokenRequest {
    @NotBlank(message = "AppKey不能为空")
    private String appKey;

    @NotBlank(message = "AppSecret不能为空")
    private String appSecret;
}
