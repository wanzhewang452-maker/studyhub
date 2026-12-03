package com.studyhub.config;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.EnvironmentVariableCredentialsProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {

    @Bean(destroyMethod = "close")
    public OSSClient ossClient() {
        System.out.println("OSSClient Bean 创建成功！");

        return OSSClient.newBuilder()
                .credentialsProvider(
                        new EnvironmentVariableCredentialsProvider()
                )
                .region("cn-hongkong")
                .build();
    }

}