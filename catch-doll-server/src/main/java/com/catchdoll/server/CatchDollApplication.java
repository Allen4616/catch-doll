package com.catchdoll.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.catchdoll.server.mapper")
public class CatchDollApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatchDollApplication.class, args);
    }

}