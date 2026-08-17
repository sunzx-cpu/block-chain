package com.kmtdz.blockChain;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;
import org.springframework.transaction.annotation.Transactional;

@ImportResource({"classpath:block-chain-dubbo.xml"})
@SpringBootApplication
@EnableDubbo
@Transactional
public class KmtdzBlockChainApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmtdzBlockChainApplication.class, args);
    }

}
