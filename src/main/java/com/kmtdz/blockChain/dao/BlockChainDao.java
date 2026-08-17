package com.kmtdz.blockChain.dao;

import com.kmtdz.blockChain.entity.*;
import com.kmtdz.blockChain.repository.*;
import com.kmtdz.blockChain.util.ToolsUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

import static com.kmtdz.blockChain.service.ExtractCommonService.timeConversion;

/**
 * 电子货币数据库操作
 */
@Repository
public class BlockChainDao {

    @Autowired
    private ToolsUtil toolsUtil;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private ETHRecordRepository ethRecordRepository;
    @Autowired
    private PayerETHDetailsRepository payerETHDetailsRepository;
    @Autowired
    private PayeeETHDetailsRepository payeeETHDetailsRepository;
    @Autowired
    private TransferRecordRepository transferRecordRepository;
    @Autowired
    private PayerTransferDetailsRepository payerTransferDetailsRepository;
    @Autowired
    private PayeeTransferDetailsRepository payeeTransferDetailsRepository;
    @Autowired
    private ApproveRecordRepository approveRecordRepository;
    @Autowired
    private ApproveTransactionRecordRepository approveTransactionRecordRepository;
    @Autowired
    private UserQuotaTransferDetailsRepository userQuotaTransferDetailsRepository;

    /**
     * 保存钱包
     *
     * @param password      密码
     * @param address       账户地址
     * @param mnemonicList  助记词
     * @param privateKey    私钥
     * @param publicKey     公钥
     * @param keystore      keystore
     * @param accountNumber 账号
     * @Auther sunzx
     */
    public void saveWallet(String password, String address, String mnemonicList, String privateKey, String publicKey,
                           String keystore, String accountNumber) {
        Account account = new Account();
        account.setPassword(toolsUtil.base64Encode(password).get("result").toString());
        account.setAddress(address);
        account.setMnemonicList(mnemonicList);
        account.setPrivateKey(privateKey);
        account.setPublicKey(publicKey);
        account.setKeystore(keystore);
        account.setAccountNumber(accountNumber);
        account.setCreateTime(timeConversion());
        accountRepository.insert(account);
    }

    /**
     * 保存以特币信息
     *
     * @param payer              付款人
     * @param payee              收款人
     * @param orderNumber        订单号
     * @param amount             支付金额
     * @param remarks            备注
     * @param createTime         创建时间
     * @param transactionReceipt 交易hash值
     * @author sunzx
     */
    public void saveETHRecord(String payer, String payee, String orderNumber, BigDecimal amount, String remarks,
                              String createTime, String transactionReceipt) {
        ETHRecord ethRecord = new ETHRecord();
        ethRecord.setPayer(payer);
        ethRecord.setPayee(payee);
        ethRecord.setOrderNumber(orderNumber);
        ethRecord.setAmount(amount);
        ethRecord.setRemarks(remarks);
        ethRecord.setCreateTime(createTime);
        ethRecord.setTransactionReceipt(transactionReceipt);
        ethRecordRepository.insert(ethRecord);
    }

    /**
     * 保存转账信息
     *
     * @param payer              付款人
     * @param payee              收款人
     * @param orderNumber        订单号
     * @param amount             支付金额
     * @param remarks            备注
     * @param createTime         创建时间
     * @param transactionReceipt 交易hash值
     * @author sunzx
     */
    public void saveTransferRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                   String createTime, String transactionReceipt) {
        TransferRecord transferRecord = new TransferRecord();
        transferRecord.setPayer(payer);
        transferRecord.setPayee(payee);
        transferRecord.setOrderNumber(orderNumber);
        transferRecord.setAmount(amount);
        transferRecord.setRemarks(remarks);
        transferRecord.setCreateTime(createTime);
        transferRecord.setTransactionReceipt(transactionReceipt);
        transferRecordRepository.insert(transferRecord);
    }

    /**
     * 保存授信记录
     *
     * @param payer              付款人
     * @param payee              收款人
     * @param orderNumber        订单号
     * @param amount             支付金额
     * @param remarks            备注
     * @param createTime         创建时间
     * @param transactionReceipt 交易hash值
     * @Auther sunzx
     */
    public void saveApproveRecord(String payer, String payee, long amount, String remarks,
                                  String createTime, String orderNumber, String transactionReceipt) {
        ApproveRecord approveRecord = new ApproveRecord();
        approveRecord.setPayer(payer);
        approveRecord.setPayee(payee);
        approveRecord.setAmount(amount);
        approveRecord.setRemarks(remarks);
        approveRecord.setCreateTime(createTime);
        approveRecord.setOrderNumber(orderNumber);
        approveRecord.setTransactionReceipt(transactionReceipt);
        approveRecordRepository.insert(approveRecord);
    }

    /**
     * 保存授信交易信息
     *
     * @param payer              付款人
     * @param payee              收款人
     * @param orderNumber        订单号
     * @param amount             支付金额
     * @param remarks            备注
     * @param createTime         创建时间
     * @param transactionReceipt 交易hash值
     * @Auther sunzx
     */
    public void saveApproveTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                             String createTime, String transactionReceipt) {
        ApproveTransactionRecord approveTransactionRecord = new ApproveTransactionRecord();
        approveTransactionRecord.setPayer(payer);
        approveTransactionRecord.setPayee(payee);
        approveTransactionRecord.setOrderNumber(orderNumber);
        approveTransactionRecord.setAmount(amount);
        approveTransactionRecord.setRemarks(remarks);
        approveTransactionRecord.setCreateTime(createTime);
        approveTransactionRecord.setTransactionReceipt(transactionReceipt);
        approveTransactionRecordRepository.insert(approveTransactionRecord);
    }

    /**
     * 根据账号查询用户账户信息
     *
     * @param accountNumber 账号
     * @return
     * @author sunzx
     */
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    /**
     * 根据订单查询以特币交易信息
     *
     * @param orderNumber 订单号
     * @return
     * @author sunzx
     */
    public ETHRecord findETHByOrderNumber(String orderNumber) {
        return ethRecordRepository.findByOrderNumber(orderNumber);
    }

    /**
     * 根据订单查询授信额度信息
     *
     * @param orderNumber 订单号
     * @return
     * @author sunzx
     */
    public ApproveRecord findApproveByOrderNumber(String orderNumber) {
        return approveRecordRepository.findByOrderNumber(orderNumber);
    }

    /**
     * 根据订单查询额度交易信息
     *
     * @param orderNumber 订单号
     * @return
     * @author sunzx
     */
    public ApproveTransactionRecord findApproveTransactionByOrderNumber(String orderNumber) {
        return approveTransactionRecordRepository.findByOrderNumber(orderNumber);
    }

    /**
     * 根据订单查询转账信息
     *
     * @param orderNumber 订单号
     * @return
     * @author sunzx
     */
    public TransferRecord findTransferByOrderNumber(String orderNumber) {
        return transferRecordRepository.findByOrderNumber(orderNumber);
    }

    /**
     * 保存付款账户以特币交易记录明细（扣除）
     *
     * @param payer       付款人
     * @param priceETH    交易以特币
     * @param ETH         以特币
     * @param createTime  创建时间
     * @param orderNumber 订单号
     * @author sunzx
     */
    public void savePayerETHDetailsDeduct(String payer, BigDecimal priceETH, BigDecimal ETH, String createTime, String orderNumber, String remarks) {
        PayerETHDetails payerETHDetails = new PayerETHDetails();
        payerETHDetails.setAccountNumber(payer);
        payerETHDetails.setPriceETH(new BigDecimal("-" + priceETH.toString()));
        //计算交易了的以特币
        payerETHDetails.setETH(ETH.subtract(priceETH));
        payerETHDetails.setCreateTime(createTime);
        payerETHDetails.setOrderNumber(orderNumber);
        payerETHDetails.setRemark(remarks + "扣除");
        payerETHDetailsRepository.save(payerETHDetails);
    }

    /**
     * 保存收款账户以特币交易记录明细（进账）
     *
     * @param payee       收款人
     * @param priceETH    交易以特币
     * @param ETH         以特币
     * @param createTime  创建时间
     * @param orderNumber 订单号
     * @author sunzx
     */
    public void savePayeeETHDetailsCredit(String payee, BigDecimal priceETH, BigDecimal ETH, String createTime, String orderNumber, String remarks) {
        PayeeETHDetails payeeETHDetails = new PayeeETHDetails();
        payeeETHDetails.setAccountNumber(payee);
        payeeETHDetails.setPriceETH(priceETH);
        //计算交易了的以特币
        payeeETHDetails.setETH(ETH.add(priceETH));
        payeeETHDetails.setCreateTime(createTime);
        payeeETHDetails.setOrderNumber(orderNumber);
        payeeETHDetails.setRemark(remarks + "进账");
        payeeETHDetailsRepository.save(payeeETHDetails);
    }

    /**
     * 保存付款账户转账交易记录明细（扣除）
     *
     * @param payer        付款人
     * @param priceBalance 交易余额
     * @param balance      余额
     * @param createTime   创建时间
     * @param orderNumber  订单号
     * @author sunzx
     */
    public void savePayerTransferDetailsDeduct(String payer, BigDecimal priceBalance, BigDecimal balance, String createTime, String orderNumber, String remarks) {
        PayerTransferDetails payerTransferDetails = new PayerTransferDetails();
        payerTransferDetails.setAccountNumber(payer);
        payerTransferDetails.setPriceBalance(new BigDecimal("-" + priceBalance.toString()));
        //计算交易了的余额
        payerTransferDetails.setBalance(balance.subtract(priceBalance));
        payerTransferDetails.setCreateTime(createTime);
        payerTransferDetails.setOrderNumber(orderNumber);
        payerTransferDetails.setRemark(remarks + "扣除");
        payerTransferDetailsRepository.save(payerTransferDetails);
    }

    /**
     * 保存收款账户转账交易记录明细（进账）
     *
     * @param payee        收款人
     * @param priceBalance 交易余额
     * @param balance      余额
     * @param createTime   创建时间
     * @param orderNumber  订单号
     * @author sunzx
     */
    public void savePayeeTransferDetailsCredit(String payee, BigDecimal priceBalance, BigDecimal balance, String createTime, String orderNumber, String remarks) {
        PayeeTransferDetails payeeTransferDetails = new PayeeTransferDetails();
        payeeTransferDetails.setAccountNumber(payee);
        payeeTransferDetails.setPriceBalance(priceBalance);
        //计算交易了的余额
        payeeTransferDetails.setBalance(balance.add(priceBalance));
        payeeTransferDetails.setCreateTime(createTime);
        payeeTransferDetails.setOrderNumber(orderNumber);
        payeeTransferDetails.setRemark(remarks + "进账");
        payeeTransferDetailsRepository.save(payeeTransferDetails);
    }

    /**
     * 保存付款用户授信额度交易记录明细（扣除）
     *
     * @param userId      用户Id
     * @param priceQuota  交易额度
     * @param quota       额度
     * @param createTime  创建时间
     * @param orderNumber 订单号
     * @author sunzx
     */
    public void saveUserQuotaTransferDetailsDeduct(String userId, BigDecimal priceQuota, BigDecimal quota, String createTime, String orderNumber, String remarks) {
        UserQuotaTransferDetails userQuotaTransferDetails = new UserQuotaTransferDetails();
        userQuotaTransferDetails.setUserId(userId);
        userQuotaTransferDetails.setPriceQuota(new BigDecimal("-" + priceQuota.toString()));
        //计算交易了的额度
        userQuotaTransferDetails.setQuota(quota.subtract(priceQuota));
        userQuotaTransferDetails.setCreateTime(createTime);
        userQuotaTransferDetails.setOrderNumber(orderNumber);
        userQuotaTransferDetails.setRemark(remarks + "扣除");
        userQuotaTransferDetailsRepository.save(userQuotaTransferDetails);
    }

    /**
     * 保存收款用户授信额度交易记录明细（进账）
     *
     * @param userId      用户Id
     * @param priceQuota  交易额度
     * @param quota       额度
     * @param createTime  创建时间
     * @param orderNumber 订单号
     * @author sunzx
     */
    public void saveUserQuotaTransferDetailsCredit(String userId, BigDecimal priceQuota, BigDecimal quota, String createTime, String orderNumber, String remarks) {
        UserQuotaTransferDetails userQuotaTransferDetails = new UserQuotaTransferDetails();
        userQuotaTransferDetails.setUserId(userId);
        userQuotaTransferDetails.setPriceQuota(priceQuota);
        //计算交易了的额度
        userQuotaTransferDetails.setQuota(quota.add(priceQuota));
        userQuotaTransferDetails.setCreateTime(createTime);
        userQuotaTransferDetails.setOrderNumber(orderNumber);
        userQuotaTransferDetails.setRemark(remarks + "进账");
        userQuotaTransferDetailsRepository.save(userQuotaTransferDetails);
    }

}
