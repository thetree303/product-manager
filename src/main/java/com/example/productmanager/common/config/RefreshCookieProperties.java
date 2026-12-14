package com.example.productmanager.common.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.auth.refresh-cookie")
@Validated
public record RefreshCookieProperties(
        @NotBlank
        String name,

        boolean secure,

        @NotBlank
        String sameSite,

        @NotBlank
        String path
) {

}
