package com.base.mums.verification.adapter;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.base.mums")
@MapperScan("com.base.mums.**.mapper")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.base.mums.verification")
public class VerificationApplication {
    public static void main(String[] args) { SpringApplication.run(VerificationApplication.class, args); }
}
