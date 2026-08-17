package com.kmtdz.blockChain.controller;

import com.kmtdz.blockChain.entity.ResponseMessage;
import com.kmtdz.blockChain.service.BlockChainService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/blockChain")
public class BlockChainController {

    @Autowired
    private BlockChainService blockChainService;

    /**
     * 查询账户余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/getAccountBalance")
    public ResponseMessage getAccountBalance(String accountNumber) {
        return blockChainService.getAccountBalance(accountNumber);
    }

    /**
     * 查询账户以特币余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/getAccountBalanceETH")
    public ResponseMessage getAccountBalanceETH(String accountNumber) {
        return blockChainService.getAccountBalanceETH(accountNumber);
    }

    /**
     * 创建钱包
     *
     * @param password 密码
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/createWallet")
    public ResponseMessage createUserWallet(String password, String accountNumber) {
        return blockChainService.createWallet(password, accountNumber);
    }

    /**
     * 转以特币（区块链以太币，用来支付手续费和运算服务费的媒介）
     *
     * @param amount      金额
     * @param payer       付款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transferETH")
    public ResponseMessage transferETH(String amount, String payer, String payee, String orderNumber, String remarks) {
        return blockChainService.transferETH(amount, payer, payee, orderNumber, remarks);
    }

    /**
     * 转账交易（允许在区块链进行交易的数字货币）
     *
     * @param amount      金额
     * @param payer       收款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transfer")
    public ResponseMessage transfer(long amount, String payer, String payee, String orderNumber, String remarks) {
        return blockChainService.transfer(amount, payer, payee, orderNumber, remarks);
    }

    /**
     * 授信额度
     *
     * @param amount      金额
     * @param payee       授信人
     * @param operate     操作者
     * @param orderNumber 授信单号
     * @param orderNumber 授信单号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/approveBalance")
    public ResponseMessage approveBalance(long amount, String payee, String operate, String orderNumber) {
        return blockChainService.approveBalance(amount, payee, operate, orderNumber);
    }

    /**
     * 查询授信额度
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @PostMapping("/queryApproveBalance")
    public ResponseMessage queryApproveBalance(String accountNumber) {
        return blockChainService.queryApproveBalance(accountNumber);
    }

    /**
     * 授信额度支付
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    @PostMapping("/transferFromAllowance")
    public ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks) {
        return blockChainService.transferFromAllowance(amount, payer, payee, orderNumber, remarks);
    }

}
