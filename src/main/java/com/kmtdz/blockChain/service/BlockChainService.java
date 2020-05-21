package com.kmtdz.blockChain.service;

import com.kmtdz.blockChain.entity.ResponseMessage;

import java.math.BigDecimal;

/**
 * 电子货币service接口
 */
public interface BlockChainService {

    /**
     * 查询账户ETH代币余额
     *
     * @param userId 关联的用户id
     * @return
     * @Auther sunzx
     */
    public ResponseMessage getBalanceOfBitCoin(String userId);

    /**
     * 查询账户ETH余额
     *
     * @param userId 关联的用户id
     * @return
     * @Auther sunzx
     */
    public String getBalanceOfETH(String userId);

    /**
     * 查询系统账户余额
     *
     * @param accountRemark 账户标识
     * @return
     */
    public ResponseMessage getSystemUserBalanceOfBitCoin(String accountRemark);

    /**
     * 查询系统账户以特币余额
     *
     * @param accountRemark 账户标识
     * @return
     */
    public ResponseMessage getSystemUserBalanceOfETH(String accountRemark);

    /**
     * 创建用户钱包
     *
     * @param password 密码
     * @param userId   用户id
     * @return
     * @Auther sunzx
     */
    public ResponseMessage createETHWallet(String password, String userId);

    /**
     * 创建系统钱包
     *
     * @param password
     * @param accountRemark
     * @return
     */
    public ResponseMessage createSystemWallet(String password, String accountRemark);

    /**
     * ETH交易（区块链以太币，用来支付手续费和运算服务费的媒介）
     *
     * @param amount     金额
     * @param fromUserId 发起人用户id
     * @param toUserId   目标用户id
     * @return
     * @Auther sunzx
     */
    public String transferETHWallet(BigDecimal amount, String fromUserId, String toUserId);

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
    public ResponseMessage transferTokenWallet(long transactionAmount, String payer, String orderNumber, String remarks, String createTime);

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
    public ResponseMessage approveBalance(long amount, String toUserId, String operate, String createTime, String orderNumber);

    /**
     * 查询授信额度
     *
     * @param toUserId 目标用户id
     * @return
     * @Auther sunzx
     */
    public ResponseMessage allowanceBalance(String toUserId);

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
    public ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks,
                                                 String createTime);

    /**
     * 分销交易
     *
     * @param amount      交易金额
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @param createTime  交易时间
     * @return
     * @Auther sunzx
     */
    public ResponseMessage distributionTransaction(long amount, String payee, String orderNumber, String remarks, String createTime);

    /**
     * 修理厂交易
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @param createTime  交易时间
     * @return
     * @Auther sunzx
     */
    public ResponseMessage workshopTransaction(long amount, String payer, String orderNumber, String remarks, String createTime);

}
