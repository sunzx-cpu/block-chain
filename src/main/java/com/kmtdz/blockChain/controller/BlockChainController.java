package com.kmtdz.blockChain.controller;

import com.kmtdz.blockChain.entity.ResponseMessage;
import com.kmtdz.blockChain.service.BlockChainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;

@RestController
@RequestMapping("/blockChain")
public class BlockChainController {

    @Autowired
    private BlockChainService blockChainService;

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
    /*@PostMapping("/getBalanceOfETH")
    public String getBalanceOfETH(String userId) {
        return blockChainService.getBalanceOfETH(userId);
    }*/

    /**
     * 创建钱包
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
     * ETH转账（区块链以太币，用来支付手续费和运算服务费的媒介）
     *
     * @param amount
     * @param fromUserId
     * @param toUserId
     * @return
     * @Auther sunzx
     */
    /*@PostMapping("/transferETHWallet")
    public String transferETHWallet(BigDecimal amount, String fromUserId, String toUserId) {
        return blockChainService.transferETHWallet(amount, fromUserId, toUserId);
    }*/

    /**
     * ETH代币转账（允许在区块链进行交易的数字货币）
     *
     * @param transactionAmount 交易金额
     * @param payer             付款人
     * @param payee             收款人
     * @param orderNumber       订单号
     * @param remarks           备注
     * @param createTime        交易时间
     * @return
     * @Auther sunzx
     */
    /*@PostMapping("/transferTokenWallet")
    public String transferTokenWallet(long transactionAmount, String payer, String payee, String orderNumber, String remarks, String createTime) {
        return blockChainService.transferTokenWallet(transactionAmount, payer, payee, orderNumber, remarks, createTime);
    }*/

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
}
