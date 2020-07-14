package com.kmtdz.blockChain.dao;

import com.kmtdz.blockChain.entity.*;
import com.kmtdz.blockChain.repository.*;
import com.kmtdz.blockChain.util.ToolsUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 电子货币数据库操作
 */
@Repository
public class BlockChainDao {

    @Autowired
    private ToolsUtil toolsUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SystemUserRepository systemUserRepository;
    @Autowired
    private TransactionRecordRepository transactionRecordRepository;
    @Autowired
    private ApproveRecordRepository approveRecordRepository;
    @Autowired
    private ApproveTransactionRecordRepository approveTransactionRecordRepository;
    @Autowired
    private DistributionTransactionRecordRepository distributionTransactionRecordRepository;
    @Autowired
    private WorkshopTransactionRecordRepository workshopTransactionRecordRepository;
    @Autowired
    private WxTransactionRecordRepository wxTransactionRecordRepository;
    @Autowired
    private WithDrawTransactionRecordRepository withDrawTransactionRecordRepository;
    @Autowired
    private CommonTransferRecordRepository commonTransferRecordRepository;

    /**
     * 保存用户钱包
     *
     * @param password
     * @param address
     * @param mnemonicList
     * @param privateKey
     * @param publicKey
     * @param keystore
     * @param userId
     * @Auther sunzx
     */
    public void saveUser(String password, String address, String mnemonicList, String privateKey, String publicKey,
                         String keystore, String userId) {
        User user = new User();
        user.setPassword(toolsUtil.base64Encode(password).get("result").toString());
        user.setAddress(address);
        user.setMnemonicList(mnemonicList);
        user.setPrivateKey(privateKey);
        user.setPublicKey(publicKey);
        user.setKeystore(keystore);
        user.setUserId(userId);
        user.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        userRepository.insert(user);
    }

    /**
     * 保存系统钱包
     *
     * @param password
     * @param address
     * @param mnemonicList
     * @param privateKey
     * @param publicKey
     * @param keystore
     * @param accountRemark
     * @Auther sunzx
     */
    public void saveSystemUser(String password, String address, String mnemonicList, String privateKey, String publicKey,
                               String keystore, String accountRemark) {
        SystemUser systemUser = new SystemUser();
        systemUser.setPassword(toolsUtil.base64Encode(password).get("result").toString());
        systemUser.setAddress(address);
        systemUser.setMnemonicList(mnemonicList);
        systemUser.setPrivateKey(privateKey);
        systemUser.setPublicKey(publicKey);
        systemUser.setKeystore(keystore);
        systemUser.setAccountRemark(accountRemark);
        systemUser.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        systemUserRepository.insert(systemUser);
    }

    /**
     * 保存余额交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param transactionAmount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @Auther sunzx
     */
    public void saveTransactionRecord(String payer, String payee, String orderNumber, long transactionAmount, String remarks,
                                      String createTime, String transactionReceipt, int status) {
        TransactionRecord transactionRecord = new TransactionRecord();
        transactionRecord.setPayer(payer);
        transactionRecord.setPayee(payee);
        transactionRecord.setOrderNumber(orderNumber);
        transactionRecord.setTransactionAmount(transactionAmount);
        transactionRecord.setRemarks(remarks);
        transactionRecord.setCreateTime(createTime);
        transactionRecord.setTransactionReceipt(transactionReceipt);
        transactionRecord.setStatus(status);
        transactionRecordRepository.insert(transactionRecord);
    }

    /**
     * 保存授信记录
     *
     * @param payer
     * @param payee
     * @param amount
     * @param remarks
     * @param createTime
     * @param status
     * @Auther sunzx
     */
    public void saveApproveRecord(String payer, String payee, long amount, String remarks,
                                  String createTime, int status, String orderNumber) {
        ApproveRecord approveRecord = new ApproveRecord();
        approveRecord.setPayer(payer);
        approveRecord.setPayee(payee);
        approveRecord.setAmount(amount);
        approveRecord.setRemarks(remarks);
        approveRecord.setCreateTime(createTime);
        approveRecord.setStatus(status);
        approveRecord.setOrderNumber(orderNumber);
        approveRecordRepository.insert(approveRecord);
    }

    /**
     * 保存授信交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param amount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @Auther sunzx
     */
    public void saveApproveTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                             String createTime, String transactionReceipt, int status) {
        ApproveTransactionRecord approveTransactionRecord = new ApproveTransactionRecord();
        approveTransactionRecord.setPayer(payer);
        approveTransactionRecord.setPayee(payee);
        approveTransactionRecord.setOrderNumber(orderNumber);
        approveTransactionRecord.setAmount(amount);
        approveTransactionRecord.setRemarks(remarks);
        approveTransactionRecord.setCreateTime(createTime);
        approveTransactionRecord.setTransactionReceipt(transactionReceipt);
        approveTransactionRecord.setStatus(status);
        approveTransactionRecordRepository.insert(approveTransactionRecord);
    }

    /**
     * 保存分销交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param amount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @param status
     * @Auther sunzx
     */
    public void saveDistributionTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                                  String createTime, String transactionReceipt, int status) {
        DistributionTransactionRecord distributionTransactionRecord = new DistributionTransactionRecord();
        distributionTransactionRecord.setPayer(payer);
        distributionTransactionRecord.setPayee(payee);
        distributionTransactionRecord.setOrderNumber(orderNumber);
        distributionTransactionRecord.setAmount(amount);
        distributionTransactionRecord.setRemarks(remarks);
        distributionTransactionRecord.setCreateTime(createTime);
        distributionTransactionRecord.setTransactionReceipt(transactionReceipt);
        distributionTransactionRecord.setStatus(status);
        distributionTransactionRecordRepository.insert(distributionTransactionRecord);
    }

    /**
     * 保存修理厂交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param amount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @param status
     * @Auther sunzx
     */
    public void saveWorkshopTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                              String createTime, String transactionReceipt, int status) {
        WorkshopTransactionRecord workshopTransactionRecord = new WorkshopTransactionRecord();
        workshopTransactionRecord.setPayer(payer);
        workshopTransactionRecord.setPayee(payee);
        workshopTransactionRecord.setOrderNumber(orderNumber);
        workshopTransactionRecord.setAmount(amount);
        workshopTransactionRecord.setRemarks(remarks);
        workshopTransactionRecord.setCreateTime(createTime);
        workshopTransactionRecord.setTransactionReceipt(transactionReceipt);
        workshopTransactionRecord.setStatus(status);
        workshopTransactionRecordRepository.insert(workshopTransactionRecord);
    }

    /**
     * 保存微信交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param amount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @param status
     * @Auther sunzx
     */
    public void saveWxTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                        String createTime, String transactionReceipt, int status) {
        WxTransactionRecord wxTransactionRecord = new WxTransactionRecord();
        wxTransactionRecord.setPayer(payer);
        wxTransactionRecord.setPayee(payee);
        wxTransactionRecord.setOrderNumber(orderNumber);
        wxTransactionRecord.setAmount(amount);
        wxTransactionRecord.setRemarks(remarks);
        wxTransactionRecord.setCreateTime(createTime);
        wxTransactionRecord.setTransactionReceipt(transactionReceipt);
        wxTransactionRecord.setStatus(status);
        wxTransactionRecordRepository.insert(wxTransactionRecord);
    }

    /**
     * 保存提现交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param amount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @param status
     * @Auther sunzx
     */
    public void saveWithDrawTransactionRecord(String payer, String payee, String orderNumber, long amount, String remarks,
                                        String createTime, String transactionReceipt, int status) {
        WithDrawTransactionRecord withDrawTransactionRecord = new WithDrawTransactionRecord();
        withDrawTransactionRecord.setPayer(payer);
        withDrawTransactionRecord.setPayee(payee);
        withDrawTransactionRecord.setOrderNumber(orderNumber);
        withDrawTransactionRecord.setAmount(amount);
        withDrawTransactionRecord.setRemarks(remarks);
        withDrawTransactionRecord.setCreateTime(createTime);
        withDrawTransactionRecord.setTransactionReceipt(transactionReceipt);
        withDrawTransactionRecord.setStatus(status);
        withDrawTransactionRecordRepository.insert(withDrawTransactionRecord);
    }

    /**
     * 保存公共交易信息
     *
     * @param payer
     * @param payee
     * @param orderNumber
     * @param transactionAmount
     * @param remarks
     * @param createTime
     * @param transactionReceipt
     * @Auther sunzx
     */
    public void saveCommonTransferRecord(String payer, String payee, String orderNumber, long transactionAmount, String remarks,
                                      String createTime, String transactionReceipt, int status) {
        CommonTransferRecord commonTransferRecord = new CommonTransferRecord();
        commonTransferRecord.setPayer(payer);
        commonTransferRecord.setPayee(payee);
        commonTransferRecord.setOrderNumber(orderNumber);
        commonTransferRecord.setTransactionAmount(transactionAmount);
        commonTransferRecord.setRemarks(remarks);
        commonTransferRecord.setCreateTime(createTime);
        commonTransferRecord.setTransactionReceipt(transactionReceipt);
        commonTransferRecord.setStatus(status);
        commonTransferRecordRepository.insert(commonTransferRecord);
    }
}
