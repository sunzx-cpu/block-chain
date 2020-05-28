package com.kmtdz.blockChain.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author sunzx
 * @Date 2020/5/27 16:28
 * @Version 1.0
 */
@Configuration
public class RabbitDeadConfig {

    @Bean
    public Queue deadQueue() {
        Map<String, Object> params = new HashMap<>();
        params.put("x-dead-letter-exchange", "DeadExchange");
        params.put("x-dead-letter-routing-key", "DeadRouting");
        return new Queue("deadQueue",true, false, false, params);
    }

    @Bean
    DirectExchange deadExchange() {
        return new DirectExchange("deadExchange");
    }

    @Bean
    Binding bindingTestDeadQueue() {
        return BindingBuilder.bind(deadQueue()).to(deadExchange()).with("deadRouting");
    }

}
