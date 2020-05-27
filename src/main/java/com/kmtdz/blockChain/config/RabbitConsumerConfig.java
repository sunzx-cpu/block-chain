package com.kmtdz.blockChain.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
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

    /**
     * 交换机 起名：blockChainExchangeCall
     *
     * @return
     */
    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange("blockChainExchangeCall", true, false);
    }

    /**
     * 绑定  将队列和交换机绑定, 并设置用于匹配键：blockChainKeyCall
     *
     * @return
     */
    @Bean
    public Binding binding() {
        return BindingBuilder.bind(queue()).to(directExchange()).with("blockChainKeyCall");
    }

}
