package com.share.linxiang;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.share.linxiang.mapper")
public class LinxiangApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinxiangApplication.class, args);
    }

}
