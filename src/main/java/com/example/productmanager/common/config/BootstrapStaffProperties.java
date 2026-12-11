package com.example.productmanager.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap.staff")
public record BootstrapStaffProperties(
        boolean enabled,
        String username,
        String password
) {

}
