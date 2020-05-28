package com.kmtdz.blockChain.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 消息队列消费端配置类
 *
 * @Author sunzx
 * @Date 2020/5/25 16:16
 * @Version 1.0
 */
@Configuration
public class RabbitConsumerConfig {

    /**
     * 队列 起名：blockChainQueueCall
     *
     * @return
     */
    @Bean
    public Queue queue() {
        return new Queue("blockChainQueueCall", true);
    }

}
