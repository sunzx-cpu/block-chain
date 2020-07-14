package com.kmtdz.blockChain.controller;

import com.kmtdz.blockChain.entity.ResponseMessage;
import com.kmtdz.blockChain.service.BlockChainService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/blockChain")
public class BlockChainController {

    @Autowired
    private BlockChainService blockChainService;
    @Autowired
    RabbitTemplate rabbitTemplate;  //使用RabbitTemplate,这提供了接收/发送等等方法

    /**
     * 查询账户ETH代币余额
     *
     * @param userId
     * @return
     * @Auther sunzx
     */
    @PostMapping("/getBalanceOfBitCoin")
    public ResponseMessage getBalanceOfBitCoin(String userId) {
        return blockChainService.getBalanceOfBitCoin(userId);
    }

    /**
     * 查询账户ETH余额
     *
     * @param userId
     * @return
     * @Auther sunzx
     */
    @PostMapping("/getBalanceOfETH")
    public ResponseMessage getBalanceOfETH(String userId) {
        return blockChainService.getBalanceOfETH(userId);
    }

    /**
     * 查询系统账户余额
     *
     * @param accountRemark
     * @return
     */
    @PostMapping("/getSystemUserBalanceOfBitCoin")
    public ResponseMessage getSystemUserBalanceOfBitCoin(String accountRemark) {
        return blockChainService.getSystemUserBalanceOfBitCoin(accountRemark);
    }

    /**
     * 查询系统账户以特币余额
     *
     * @param accountRemark
     * @return
     */
    @PostMapping("/getSystemUserBalanceOfETH")
    public ResponseMessage getSystemUserBalanceOfETH(String accountRemark) {
        return blockChainService.getSystemUserBalanceOfETH(accountRemark);
    }

    /**
     * 创建用户钱包
     *
     * @param password
     * @param userId
     * @return
     * @Auther sunzx
     */
    @PostMapping("/createETHWallet")
    public ResponseMessage createETHWallet(String password, String userId) {
        return blockChainService.createETHWallet(password, userId);
    }

    /**
     * 创建系统账户钱包
     *
     * @param password
     * @param accountRemark
     * @return
     * @Auther sunzx
     */
    @PostMapping("/createSystemWallet")
    public ResponseMessage createSystemWallet(String password, String accountRemark) {
        return blockChainService.createSystemWallet(password, accountRemark);
    }

    /**
     * ETH转账（区块链以太币，用来支付手续费和运算服务费的媒介）
     *
     * @param transactionAmount
     * @param payer
     * @param orderNumber
     * @param remarks
     * @param createTime
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transferETHWallet")
    public ResponseMessage transferETHWallet(long transactionAmount, String payer, String orderNumber, String remarks, String createTime) {
        return blockChainService.transferTokenWallet(transactionAmount, payer, orderNumber, remarks, createTime);
    }

    /**
     * 余额支付（允许在区块链进行交易的数字货币）
     *
     * @param transactionAmount 交易金额
     * @param payer             付款人
     * @param orderNumber       订单号
     * @param remarks           备注
     * @param createTime        交易时间
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transferTokenWallet")
    public ResponseMessage transferTokenWallet(long transactionAmount, String payer, String orderNumber, String remarks, String createTime) {
        return blockChainService.transferTokenWallet(transactionAmount, payer, orderNumber, remarks, createTime);
    }

    /**
     * 授信额度
     *
     * @param amount      金额
     * @param toUserId    目标用户id
     * @param operate     操作者
     * @param createTime  授信时间
     * @param orderNumber 授信单号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/approveBalance")
    public ResponseMessage approveBalance(long amount, String toUserId, String operate, String createTime, String orderNumber) {
        return blockChainService.approveBalance(amount, toUserId, operate, createTime, orderNumber);
    }

    /**
     * 查询授信额度
     *
     * @param toUserId 目标用户
     * @return
     * @Auther sunzx
     */
    @PostMapping("/allowanceBalance")
    public ResponseMessage allowanceBalance(String toUserId) {
        return blockChainService.allowanceBalance(toUserId);
    }

    /**
     * 授信额度支付
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @param createTime  交易时间
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transferFromAllowance")
    public ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks,
                                                 String createTime) {
        return blockChainService.transferFromAllowance(amount, payer, payee, orderNumber, remarks, createTime);
    }

    /**
     * 提现交易
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param orderNumber 提现订单号
     * @param remarks     备注
     * @param createTime  交易时间
     * @return
     * @Auther sunzx
     */
    @PostMapping("/withDrawTransaction")
    public ResponseMessage withDrawTransaction(long amount, String payer, String orderNumber, String remarks,
                                               String createTime) {
        return blockChainService.withDrawTransaction(amount, payer, orderNumber, remarks, createTime);
    }

    /**
     * 公共交易
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param payee       收款人
     * @param sysPayer    系统付款人
     * @param sysPayee    系统收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @param createTime  交易时间
     * @param type        调用类型(1->用户与用户交易，2->用户与系统账户交易，3->系统账户与系统账户交易，4->系统账户与用户交易)
     * @return
     * @Auther sunzx
     */
    @PostMapping("/commonTransfer")
    public ResponseMessage commonTransfer(long amount, String payer, String payee, String sysPayer, String sysPayee, String orderNumber, String remarks, String createTime, int type) {
        return blockChainService.commonTransfer(amount, payer, payee, sysPayer, sysPayee, orderNumber, remarks, createTime, type);
    }

    /**
     * 消息队列测试
     *
     * @return
     */
    @GetMapping("/sendDirectMessage")
    public String sendDirectMessage() {
        String messageId = String.valueOf(UUID.randomUUID());
        String messageData = "test message, hello!";
        String createTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Map<String, Object> map = new HashMap<>();
        map.put("messageId", messageId);
        map.put("messageData", messageData);
        map.put("createTime", createTime);
        //将消息携带绑定键值：TestDirectRouting 发送到交换机TestDirectExchange
        rabbitTemplate.convertAndSend("blockChainExchangeCall", "blockChainKeyResult", map);
        return "ok";
    }
}
