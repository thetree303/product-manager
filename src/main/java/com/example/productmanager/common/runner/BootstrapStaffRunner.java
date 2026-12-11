package com.example.productmanager.common.runner;

import com.example.productmanager.common.config.BootstrapStaffProperties;
import com.example.productmanager.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapStaffRunner implements ApplicationRunner {
    private final UserService userService;
    private final BootstrapStaffProperties properties;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        userService.createBootstrap(properties);
    }
}
