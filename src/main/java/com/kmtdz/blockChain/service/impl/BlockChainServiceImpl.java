package com.kmtdz.blockChain.service.impl;

import com.kmtdz.blockChain.Erc20NiceToken;
import com.kmtdz.blockChain.dao.BlockChainDao;
import com.kmtdz.blockChain.entity.*;
import com.kmtdz.blockChain.repository.*;
import com.kmtdz.blockChain.service.BlockChainService;
import com.kmtdz.blockChain.service.ExtractCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Transfer;
import org.web3j.utils.Convert;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import static com.kmtdz.blockChain.service.ExtractCommonService.timeConversion;

/**
 * 电子货币实现类
 */
@Slf4j
public class BlockChainServiceImpl implements BlockChainService {

    @Autowired
    private Erc20Properties erc20Properties;
    @Autowired
    private Web3j web3j;
    @Autowired
    private BlockChainDao blockChainDao;
    @Autowired
    private ExtractCommonService extractCommonService;

    /**
     * 查询账户余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage getAccountBalance(String accountNumber) {
        Account account = blockChainDao.findByAccountNumber(accountNumber);
        if (StringUtils.isEmpty(account)) {
            return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
        }
        //加载合约
        Erc20NiceToken erc20NiceToken = extractCommonService.loadContract(account.getAddress());
        try {
            //判断合约
            if (extractCommonService.isContract(erc20NiceToken) == null) {
                BigInteger balance = erc20NiceToken.balanceOf(new Address(account.getAddress())).send().getValue();
                log.info("【账户 {} 余额: {}】", account.getAddress(), balance);
                Map map = new HashMap();
                map.put("balance", balance);
                return ResponseMessage.newOkInstance(map, "查询账户余额成功");
            } else {
                return extractCommonService.isContract(erc20NiceToken);
            }
        } catch (Exception e) {
            log.info("【查询账户 {} 余额失败】", account.getAddress(), e);
            return ResponseMessage.newErrorInstance("查询账户余额失败", e);
        }
    }

    /**
     * 查询账户以特币余额
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage getAccountBalanceETH(String accountNumber) {
        Account account = blockChainDao.findByAccountNumber(accountNumber);
        if (StringUtils.isEmpty(account)) {
            return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
        }
        try {
            BigInteger amountWei = web3j.ethGetBalance(account.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            Map map = new HashMap();
            map.put("ETH", Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER));
            return ResponseMessage.newOkInstance(map, "查询账户以特币成功");
//            return String.valueOf(Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER).toBigInteger());
        } catch (IOException e) {
            log.info("【查询账户 {} 以特币失败】", account.getAddress(), e);
            return ResponseMessage.newErrorInstance("查询账户以特币失败");
        }
    }

    /**
     * 创建钱包
     *
     * @param password      密码
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage createWallet(String password, String accountNumber) {
        try {
            if (blockChainDao.findByAccountNumber(accountNumber) != null) {
                return ResponseMessage.newAcceptInstance("用户钱包已存在");
            }
            Map<String, String> map = extractCommonService.createWallet(password);
            //保存用户钱包
            blockChainDao.saveWallet(password, map.get("address"), map.get("mnemonicList"), map.get("privateKey"),
                    map.get("publicKey"), map.get("keystore"), accountNumber);
            return ResponseMessage.newOkInstance("创建用户钱包成功");
        } catch (Exception e) {
            log.info("创建用户钱包失败", e);
            return ResponseMessage.newErrorInstance("创建用户钱包失败", e);
        }
    }

    /**
     * 转以特币
     *
     * @param amount      金额
     * @param payer       付款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage transferETH(String amount, String payer, String payee, String orderNumber, String remarks) {
        //查询是否有订单记录
        ETHRecord ethRecord = blockChainDao.findETHByOrderNumber(orderNumber);
        //判断是否有订单记录
        if (ethRecord == null) {
            Account payerAccount = blockChainDao.findByAccountNumber(payer);
            Account payeeAccount = blockChainDao.findByAccountNumber(payee);
            if (StringUtils.isEmpty(payerAccount) || StringUtils.isEmpty(payeeAccount)) {
                return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
            }
            try {
                //判断付款账户以特币是否充足
                extractCommonService.isPayEnoughOfETH(payerAccount, orderNumber, remarks);
                //加载转账所需的凭证，用私钥
                Credentials credentials = Credentials.create(payerAccount.getPrivateKey());

                //交易前查询付款账户以特币余额
                Map<String, Object> responsePayerMap = (Map<String, Object>) getAccountBalanceETH(payer).getData();
                BigDecimal payerETH = new BigDecimal(responsePayerMap.get("ETH").toString());
                //交易前查询收款账户以特币余额
                Map<String, Object> responsePayeeMap = (Map<String, Object>) getAccountBalanceETH(payee).getData();
                BigDecimal payeeETH = new BigDecimal(responsePayeeMap.get("ETH").toString());

                TransactionReceipt transactionReceipt = Transfer.sendFunds(web3j, credentials, payeeAccount.getAddress(), new BigDecimal(amount), Convert.Unit.ETHER).sendAsync().get();
                // 判断交易hash是否成功
                extractCommonService.isTransactionHash(transactionReceipt);

                //保存以特币信息
                blockChainDao.saveETHRecord(payer, payee, orderNumber, new BigDecimal(amount), remarks, timeConversion(), transactionReceipt.toString());
                //保存以特币交易记录明细到付款账户
                blockChainDao.savePayerETHDetailsDeduct(payer, new BigDecimal(amount), payerETH, timeConversion(), orderNumber, remarks);
                //保存以特币交易记录明细到收款账户
                blockChainDao.savePayeeETHDetailsCredit(payee, new BigDecimal(amount), payeeETH, timeConversion(), orderNumber, remarks);

                Map map = new HashMap();
                map.put("payer", payer);
                map.put("payee", payee);
                map.put("amount", amount);
                map.put("orderNumber", orderNumber);
                log.info("【账户 {} 转 {} 个以特币到账户 {} 成功，订单号为 {}】", payer, amount, payee, orderNumber);
                return ResponseMessage.newOkInstance(map, "转以特币成功");

            } catch (Exception e) {
                log.info("【账户 {} 转 {} 个以特币到账户 {} 失败 {}，订单号为 {}】", payer, amount, payee, e, orderNumber);
                return ResponseMessage.newErrorInstance("转以特币失败", e);
            }
        } else {
            return ResponseMessage.newAcceptInstance("该订单已存在");
        }
    }

    /**
     * 转账交易（允许在区块链进行交易的数字货币）
     *
     * @param amount      交易金额
     * @param payer       付款人
     * @param payee       收款人
     * @param orderNumber 订单号
     * @param remarks     备注
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage transfer(long amount, String payer, String payee, String orderNumber, String remarks) {
        //查询是否有订单记录
        TransferRecord transactionRecord = blockChainDao.findTransferByOrderNumber(orderNumber);
        //判断是否有订单记录
        if (transactionRecord == null) {
            Account payerAccount = blockChainDao.findByAccountNumber(payer);
            Account payeeAccount = blockChainDao.findByAccountNumber(payee);
            if (StringUtils.isEmpty(payerAccount) || StringUtils.isEmpty(payeeAccount)) {
                return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
            }
            //加载转账所需的凭证
            Erc20NiceToken erc20NiceToken = extractCommonService.loadEvidence(payerAccount.getPrivateKey());
            try {
                //判断合约
                extractCommonService.isContract(erc20NiceToken);
                //判断付款账户有余额才可以交易
                extractCommonService.isPayBalance(erc20NiceToken, payerAccount.getAddress(), amount);
                //判断主账户以特币
                extractCommonService.isPayEnoughOfETH(payerAccount, orderNumber, remarks);

                //交易前查询付款账户余额
                Map<String, Object> responsePayerMap = (Map<String, Object>) getAccountBalance(payer).getData();
                BigDecimal payerBalance = new BigDecimal(responsePayerMap.get("balance").toString());
                //交易前查询收款账户余额
                Map<String, Object> responsePayeeMap = (Map<String, Object>) getAccountBalance(payee).getData();
                BigDecimal payeeBalance = new BigDecimal(responsePayeeMap.get("balance").toString());

                //转账
                TransactionReceipt transactionReceipt = erc20NiceToken.transfer(new Address(payeeAccount.getAddress()), new Uint256(amount)).sendAsync().get();
                // 判断交易是否成功
                extractCommonService.isTransactionReceipt(transactionReceipt);

                //保存交易信息到数据库
                blockChainDao.saveTransferRecord(payerAccount.getAccountNumber(), payee, orderNumber, amount, remarks, timeConversion(),
                        transactionReceipt.toString());
                //保存余额交易记录明细到付款账户
                blockChainDao.savePayerTransferDetailsDeduct(payerAccount.getAccountNumber(), new BigDecimal(amount), payerBalance, timeConversion(), orderNumber, remarks);
                //保存余额交易记录明细到收款账户
                blockChainDao.savePayeeTransferDetailsCredit(payee, new BigDecimal(amount), payeeBalance, timeConversion(), orderNumber, remarks);

                Map map = new HashMap();
                map.put("payer", payer);
                map.put("payee", payee);
                map.put("amount", amount);
                map.put("orderNumber", orderNumber);

                log.info("【账户 {} 转账 {} 到账户 {} 成功，订单号为 {}】", payer, amount, payee, orderNumber);
                return ResponseMessage.newOkInstance(map, "转账成功");
            } catch (Exception e) {
                log.info("【账户 {} 转账 {} 到账户 {} 失败 {}，订单号为 {}】", payer, amount, payee, e, orderNumber);
                return ResponseMessage.newErrorInstance("转账失败", e);
            }
        } else {
            return ResponseMessage.newAcceptInstance("该订单已存在");
        }
    }

    /**
     * 授信额度
     *
     * @param amount      金额
     * @param payee       收款人
     * @param operate     操作者
     * @param orderNumber 授信单号
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage approveBalance(long amount, String payee, String operate, String orderNumber) {
        //查询是否有订单记录
        ApproveRecord approveRecord = blockChainDao.findApproveByOrderNumber(orderNumber);
        //判断是否有订单记录
        if (approveRecord == null) {
            Account payerAccount = blockChainDao.findByAccountNumber(erc20Properties.getMasterAccount());
            Account payeeAccount = blockChainDao.findByAccountNumber(payee);
            if (StringUtils.isEmpty(payerAccount) || StringUtils.isEmpty(payeeAccount)) {
                return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
            }
            //用私钥加载转账所需的凭证
            Erc20NiceToken erc20NiceToken = extractCommonService.loadEvidence(payerAccount.getPrivateKey());
            try {
                //判断合约
                extractCommonService.isContract(erc20NiceToken);
                //判断付款账户余额是否充足
                extractCommonService.isPayBalance(erc20NiceToken, payerAccount.getAddress(), amount);
                //授信额度
                TransactionReceipt transactionReceipt = erc20NiceToken.approve(new Address(payeeAccount.getAddress()), new Uint256(amount)).sendAsync().get();
                // 判断交易hash是否成功
                extractCommonService.isTransactionHash(transactionReceipt);

                //保存授信记录
                blockChainDao.saveApproveRecord(payerAccount.getAccountNumber(), payee, amount, operate + "给" + payee + "授信",
                        timeConversion(), orderNumber, transactionReceipt.toString());

                Map map = new HashMap();
                map.put("payer", payerAccount.getAccountNumber());
                map.put("payee", payee);
                map.put("amount", amount);
                map.put("orderNumber", orderNumber);

                log.info("【账户 {} 给账户 {} 授信额度 {} 成功，订单号为 {}】", payerAccount.getAccountNumber(), payee, amount, orderNumber);
                return ResponseMessage.newOkInstance(map, "授信额度成功");
            } catch (Exception e) {
                log.info("【账户 {} 给账户 {} 授信额度 {} 失败 {}，订单号为 {}】", payerAccount.getAccountNumber(), payee, amount, e, orderNumber);
                return ResponseMessage.newErrorInstance("授信额度失败", e);
            }
        } else {
            return ResponseMessage.newAcceptInstance("该订单已存在");
        }
    }

    /**
     * 查询授信额度
     *
     * @param accountNumber 账号
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage queryApproveBalance(String accountNumber) {
        Account payerAccount = blockChainDao.findByAccountNumber(erc20Properties.getMasterAccount());
        Account payeeAccount = blockChainDao.findByAccountNumber(accountNumber);
        if (StringUtils.isEmpty(payerAccount) || StringUtils.isEmpty(payeeAccount)) {
            return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
        }
        //加载转账所需的凭证
        Erc20NiceToken erc20NiceToken = extractCommonService.loadEvidence(payerAccount.getPrivateKey());
        try {
            //判断合约
            extractCommonService.isContract(erc20NiceToken);
            Uint256 transactionReceipt = erc20NiceToken.allowance(new Address(payerAccount.getAddress()), new Address(payeeAccount.getAddress())).sendAsync().get();
            log.info("查询账户 {} 给账户 {} 授信额度 {} 成功", payerAccount.getAddress(), payeeAccount.getAddress(), transactionReceipt.getValue());
            Map map = new HashMap();
            map.put("balanceValue", transactionReceipt.getValue());
            return ResponseMessage.newOkInstance(map, "查询授信额度成功");
        } catch (Exception e) {
            log.info("查询账户 {} 给账户 {} 授信额度失败", payerAccount.getAddress(), payeeAccount.getAddress());
            return ResponseMessage.newErrorInstance("查询授信额度失败", e);
        }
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
    @Override
    public ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks) {
        //查询是否有订单记录
        ApproveTransactionRecord approveTransactionRecord = blockChainDao.findApproveTransactionByOrderNumber(orderNumber);
        //判断是否有订单记录
        if (approveTransactionRecord == null) {
            Account maskerAccount = blockChainDao.findByAccountNumber(erc20Properties.getMasterAccount());
            Account payerAccount = blockChainDao.findByAccountNumber(payer);
            Account payeeAccount = blockChainDao.findByAccountNumber(payee);
            if (StringUtils.isEmpty(maskerAccount) || StringUtils.isEmpty(payerAccount) || StringUtils.isEmpty(payeeAccount)) {
                return ResponseMessage.newAcceptInstance("该账户没有钱包，请创建后重试");
            }
            //加载转账所需的凭证
            Erc20NiceToken erc20NiceToken = extractCommonService.loadEvidence(payerAccount.getPrivateKey());
            try {
                //判断合约
                extractCommonService.isContract(erc20NiceToken);
                //判断付款账户以特币是否充足，不足进行充值
                extractCommonService.isPayEnoughOfETH(payerAccount, orderNumber, remarks);
                //判断付款账户余额是否充足
                extractCommonService.isPayBalance(erc20NiceToken, maskerAccount.getAddress(), amount);
                //判断交易账户是否有额度
                Uint256 approveBalance = erc20NiceToken.allowance(new Address(maskerAccount.getAddress()), new Address(payerAccount.getAddress())).sendAsync().get();
                if (approveBalance.getValue().compareTo(new BigInteger("0")) == 0) {
                    log.info("用户" + payer + "额度不足");
                    return ResponseMessage.newAcceptInstance("用户" + payer + "额度不足");
                }
                // 交易前查询付款用户账户额度
                BigDecimal payBalance = new BigDecimal(approveBalance.toString());
                // 交易前查询收款用户账户额度
                Map<String, Object> responseUserMap = (Map<String, Object>) queryApproveBalance(payer).getData();
                BigDecimal balanceValue = new BigDecimal(responseUserMap.get("balanceValue").toString());

                // 授信交易
                TransactionReceipt transactionReceipt = erc20NiceToken.transferFrom(new Address(maskerAccount.getAddress()), new Address(payeeAccount.getAddress()), new Uint256(amount)).sendAsync().get();
                // 判断交易是否成功
                extractCommonService.isTransactionReceipt(transactionReceipt);

                //保存授信额度付款记录
                blockChainDao.saveApproveTransactionRecord(payer, payee, orderNumber, amount, remarks, timeConversion(), transactionReceipt.toString());
                //保存付款用户授信额度交易记录明细
                blockChainDao.saveUserQuotaTransferDetailsDeduct(payer, new BigDecimal(amount), payBalance, timeConversion(), orderNumber, remarks);
                //保存收款用户授信额度交易记录明细
                blockChainDao.saveUserQuotaTransferDetailsCredit(payee, new BigDecimal(amount), balanceValue, timeConversion(), orderNumber, remarks);

                Map map = new HashMap();
                map.put("payer", payer);
                map.put("payee", payee);
                map.put("amount", amount);
                map.put("orderNumber", orderNumber);

                log.info("账户 {} 给账户 {} 授信转账 {} 成功", payer, payee, amount);
                return ResponseMessage.newOkInstance(map, "授信转账" + amount + "成功");
            } catch (Exception e) {
                log.info("账户 {} 给账户 {} 授信转账 {} 失败 {}", payer, payee, amount, e);
                return ResponseMessage.newErrorInstance("授信转账" + amount + "失败", e);
            }
        } else {
            return ResponseMessage.newAcceptInstance("该订单已存在");
        }
    }
}
