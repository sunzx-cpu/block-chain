package com.kmtdz.blockChain.service;

import com.kmtdz.blockChain.entity.ResponseMessage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 电子货币service接口
 *
 * @Auther sunzx
 */
@Service
public interface BlockChainService {

    /**
     * 查询账户余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    ResponseMessage getAccountBalance(String accountNumber);

    /**
     * 查询账户以特币余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    ResponseMessage getAccountBalanceETH(String accountNumber);

    /**
     * 创建钱包
     *
     * @param password      密码
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    ResponseMessage createWallet(String password, String accountNumber);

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
    ResponseMessage transferETH(String amount, String payer, String payee, String orderNumber, String remarks);

    /**
     * 转账交易（允许在区块链进行交易的数字货币）
     *
     * @param amount      金额
     * @param payee       收款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    ResponseMessage transfer(long amount, String payer, String payee, String orderNumber, String remarks);

    /**
     * 授信额度
     *
     * @param amount      金额
     * @param payee       授信人
     * @param operate     操作者
     * @param orderNumber 授信单号
     * @return
     * @Auther sunzx
     */
    ResponseMessage approveBalance(long amount, String payee, String operate, String orderNumber);

    /**
     * 查询授信额度
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    ResponseMessage queryApproveBalance(String accountNumber);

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
    ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks);
}
