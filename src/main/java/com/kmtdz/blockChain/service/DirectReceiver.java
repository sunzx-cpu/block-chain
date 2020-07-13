package com.kmtdz.blockChain.service;

import com.kmtdz.blockChain.entity.ResponseMessage;
import com.kmtdz.blockChain.entity.TypeEnum;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

/**
 * 创建消息接收监听类
 *
 * @Author sunzx
 * @Date 2020/5/25 16:34
 * @Version 1.0
 */
@Slf4j
@Component
public class DirectReceiver {

    @Autowired
    private BlockChainService blockChainService;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 消息队列消费
     *
     * @param param
     * @param channel
     * @param message
     * @throws IOException
     * @Author sunzx
     */
    @RabbitListener(queues = "blockChainQueueCall") //监听队列名称
    @RabbitHandler
    public void consumptionQueue(Map<String, Object> param, Channel channel, Message message) throws IOException {
        String amount = "";
        String payer = "";
        String payee = "";
        String orderNumber = "";
        String remarks = "";
        String createTime = "";
        String operate = "";
        String password = "";
        String userId = "";
        String accountRemark = "";

        if (!"".equals(String.valueOf(param.get("amount")))) {
            amount = String.valueOf(param.get("amount"));
        }
        if (!"".equals(String.valueOf(param.get("payer")))) {
            payer = String.valueOf(param.get("payer"));
        }
        if (!"".equals(String.valueOf(param.get("payee")))) {
            payee = String.valueOf(param.get("payee"));
        }
        if (!"".equals(String.valueOf(param.get("orderNumber")))) {
            orderNumber = String.valueOf(param.get("orderNumber"));
        }
        if (!"".equals(String.valueOf(param.get("remarks")))) {
            remarks = String.valueOf(param.get("remarks"));
        }
        if (!"".equals(String.valueOf(param.get("createTime")))) {
            createTime = String.valueOf(param.get("createTime"));
        }
        if (!"".equals(String.valueOf(param.get("operate")))) {
            operate = String.valueOf(param.get("operate"));
        }
        if (!"".equals(String.valueOf(param.get("password")))) {
            password = String.valueOf(param.get("password"));
        }
        if (!"".equals(String.valueOf(param.get("userId")))) {
            userId = String.valueOf(param.get("userId"));
        }
        if (!"".equals(String.valueOf(param.get("accountRemark")))) {
            accountRemark = String.valueOf(param.get("accountRemark"));
        }
        //判断消息队列调用哪一个方法
        ResponseMessage responseMessage = null;
        switch (TypeEnum.getByValue((Integer) param.get("type"))) {
            case TRANSFERETH:
                responseMessage = blockChainService.transferETHWallet(Long.parseLong(amount),payer, payee);
                break;
            case TRANSFERBALANCE:
                responseMessage = blockChainService.transferTokenWallet(Long.parseLong(amount), payer, orderNumber, remarks, createTime);
                break;
            case APPROVEBALANCE:
                responseMessage = blockChainService.approveBalance(Long.parseLong(amount), payee, operate, createTime, orderNumber);
                break;
            case TRANSFERAPPROVE:
                responseMessage = blockChainService.transferFromAllowance(Long.parseLong(amount), payer, payee, orderNumber, remarks, createTime);
                break;
            case DISTRIBUTIONTRANSFER:
                responseMessage = blockChainService.distributionTransaction(Long.parseLong(amount), payee, orderNumber, remarks, createTime);
                break;
            case WORKSHOPTRANSFER:
                responseMessage = blockChainService.workshopTransaction(Long.parseLong(amount), payer, orderNumber, remarks, createTime);
                break;
            case CREATEACCWALLET:
                responseMessage = blockChainService.createETHWallet(password, userId);
                break;
            case CREATESYSWALLET:
                responseMessage = blockChainService.createSystemWallet(password, accountRemark);
                break;
            case WXTRANSFER:
                responseMessage = blockChainService.wxTransaction(Long.parseLong(amount), payee, orderNumber, remarks, createTime);
                break;
            case WITHDRAWREANSFER:
                responseMessage = blockChainService.withDrawTransaction(Long.parseLong(amount), payer, payee, orderNumber, remarks, createTime);
            default:
                break;
        }
        try {
            if (responseMessage.isStatus()){
                log.info("blockChainQueueCall消费成功消息: {}", param.toString());
            } else {
                log.info("blockChainQueueCall消费失败消息: {}", param.toString());
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            rabbitTemplate.convertAndSend("blockChainExchangeResult", "blockChainKeyResult", responseMessage);
            log.info("blockChainQueueResult提供者已返回消费信息：{}", responseMessage.toString());
        } catch (Exception e) {
            //消费异常放入死信队列
            log.info("blockChainQueueCall消费失败: {}", param.toString());
            rabbitTemplate.convertAndSend("deadExchange", "deadRouting", param);
            //返回错误信息
            responseMessage.setE(e);
            rabbitTemplate.convertAndSend("blockChainExchangeResult", "blockChainKeyResult", responseMessage);
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 消费死信队列记录
     *
     * @param param
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues = "deadQueue")
    @RabbitHandler
    public void process(Map<String, Object> param, Channel channel, Message message) throws IOException {
        try {
            log.info("DirectQueue消费者收到消息并NACK返回  : {}", param.toString());
//            channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            e.printStackTrace();
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
        }
    }

}
