package com.kmtdz.blockChain.service.impl;

import com.kmtdz.blockChain.Erc20NiceToken;
import com.kmtdz.blockChain.dao.BlockChainDao;
import com.kmtdz.blockChain.entity.*;
import com.kmtdz.blockChain.repository.SystemUserRepository;
import com.kmtdz.blockChain.repository.UserRepository;
import com.kmtdz.blockChain.service.BlockChainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Bip39Wallet;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.WalletUtils;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.ClientTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.Transfer;
import org.web3j.utils.Convert;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import static org.web3j.tx.Contract.GAS_LIMIT;
import static org.web3j.tx.ManagedTransaction.GAS_PRICE;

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
    private UserRepository userRepository;
    @Autowired
    private BlockChainDao blockChainDao;
    @Autowired
    private SystemUserRepository systemUserRepository;

    /**
     * 查询用户账户余额
     *
     * @param userId 关联的用户id
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage getBalanceOfBitCoin(String userId) {
        User user = userRepository.findByUserId(userId);
        if (StringUtils.isEmpty(user))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "用户没有钱包，请创建后重试");
        TransactionManager transactionManager = new ClientTransactionManager(web3j, user.getAddress());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, transactionManager, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(user.getAddress())).send().getValue();
            log.info("【账户 {} 余额: {}】", user.getAddress(), balanceOf);
            Map map = new HashMap();
            map.put("ETHAmount", balanceOf);
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, map, "查询账户ETH代币成功");
        } catch (Exception e) {
            log.info("【查询账户 {} ETH代币余额失败】", user.getAddress(), e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "查询账户ETH代币余额失败", e);
        }
    }

    /**
     * 查询系统账户余额
     *
     * @param accountRemark
     * @return
     */
    @Override
    public ResponseMessage getSystemUserBalanceOfBitCoin(String accountRemark) {
        SystemUser systemUser = systemUserRepository.findByAccountRemark(accountRemark);
        if (StringUtils.isEmpty(systemUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "系统用户没有钱包，请创建后重试");
        TransactionManager transactionManager = new ClientTransactionManager(web3j, systemUser.getAddress());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, transactionManager, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(systemUser.getAddress())).send().getValue();
            log.info("【账户 {} 余额: {}】", systemUser.getAddress(), balanceOf);
            Map map = new HashMap();
            map.put("ETHAmount", balanceOf);
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, map, "查询账户ETH代币成功");
        } catch (Exception e) {
            log.info("【查询账户 {} ETH代币余额失败】", systemUser.getAddress(), e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "查询账户ETH代币余额失败", e);
        }
    }

    /**
     * 查询用户账户以特币余额
     *
     * @param userId 关联的用户id
     * @return
     * @Auther sunzx
     */
    @Override
    public String getBalanceOfETH(String userId) {
        User user = userRepository.findByUserId(userId);
        if (StringUtils.isEmpty(user)) {
            return "用户没有钱包，请创建后重试";
        }
        try {
            BigInteger amountWei = web3j.ethGetBalance(user.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            return String.valueOf(Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER).toBigInteger());
        } catch (IOException e) {
            log.info("【查询账户 {} ETH余额失败】", user.getAddress(), e);
        }
        return "查询账户ETH余额失败";
    }

    /**
     * 查询系统账户以特币余额
     *
     * @param accountRemark 账户标识
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage getSystemUserBalanceOfETH(String accountRemark) {
        SystemUser systemUser = systemUserRepository.findByAccountRemark(accountRemark);
        if (StringUtils.isEmpty(systemUser)) {
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "用户没有钱包，请创建后重试");
        }
        try {
            BigInteger amountWei = web3j.ethGetBalance(systemUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            Map map = new HashMap();
            map.put("account", Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER));
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, map, "查询成功");
//            return String.valueOf(Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER).toBigInteger());
        } catch (IOException e) {
            log.info("【查询账户 {} ETH余额失败】", systemUser.getAddress(), e);
        }
        return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "查询账户ETH余额失败");
    }

    /**
     * 创建用户钱包
     *
     * @param password 密码
     * @param userId   用户id
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage createETHWallet(String password, String userId) {
        try {
            //存放keystore文件的目录
            String keystorePath = erc20Properties.getKeystorePath();

            //使用助记词要使用Bip39类型的钱包
            Bip39Wallet bip39Wallet = WalletUtils.generateBip39Wallet(password, new File(keystorePath));
            //keystore文件名
            String walletFile = bip39Wallet.getFilename();
            //助记词列表
            String mnemonicList = bip39Wallet.getMnemonic();

            File file = new File(keystorePath + walletFile);
            StringBuilder keystore = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
            String readLineContent;
            while ((readLineContent = bufferedReader.readLine()) != null) {
                keystore.append(readLineContent);
            }

            //通过助记词+密码获取钱包
            Credentials credentials = WalletUtils.loadBip39Credentials(password, mnemonicList);
            String address = credentials.getAddress();

            ECKeyPair ecKeyPair = credentials.getEcKeyPair();
            //获取私钥
            String privateKey = ecKeyPair.getPrivateKey().toString(16);
            //获取公钥
            String publicKey = ecKeyPair.getPublicKey().toString(16);

            //保存用户钱包
            blockChainDao.saveUser(password, address, mnemonicList, privateKey, publicKey, keystore.toString(), userId);

            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, "创建用户钱包成功");
        } catch (Exception e) {
            log.info("创建用户钱包失败", e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "创建用户钱包失败", e);
        }
    }

    /**
     * 创建系统钱包
     *
     * @param password      密码
     * @param accountRemark 账户标识
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage createSystemWallet(String password, String accountRemark) {
        try {
            //存放keystore文件的目录
            String keystorePath = erc20Properties.getKeystorePath();

            //使用助记词要使用Bip39类型的钱包
            Bip39Wallet bip39Wallet = WalletUtils.generateBip39Wallet(password, new File(keystorePath));
            //keystore文件名
            String walletFile = bip39Wallet.getFilename();
            //助记词列表
            String mnemonicList = bip39Wallet.getMnemonic();

            File file = new File(keystorePath + walletFile);
            StringBuilder keystore = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
            String readLineContent;
            while ((readLineContent = bufferedReader.readLine()) != null) {
                keystore.append(readLineContent);
            }

            //通过助记词+密码获取钱包
            Credentials credentials = WalletUtils.loadBip39Credentials(password, mnemonicList);
            String address = credentials.getAddress();

            ECKeyPair ecKeyPair = credentials.getEcKeyPair();
            //获取私钥
            String privateKey = ecKeyPair.getPrivateKey().toString(16);
            //获取公钥
            String publicKey = ecKeyPair.getPublicKey().toString(16);

            //保存系统钱包
            blockChainDao.saveSystemUser(password, address, mnemonicList, privateKey, publicKey, keystore.toString(),
                    accountRemark);

            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, "创建系统钱包成功");
        } catch (Exception e) {
            log.info("创建系统钱包失败", e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "创建系统钱包失败", e);
        }
    }

    /**
     * 以特币交易
     *
     * @param amount     金额
     * @param fromUserId 发起人用户id
     * @param toUserId   目标用户id
     * @return
     * @Auther sunzx
     */
    @Override
    public String transferETHWallet(BigDecimal amount, String fromUserId, String toUserId) {
        User fromUser = userRepository.findByUserId(fromUserId);
        User toUser = userRepository.findByUserId(toUserId);
        if (StringUtils.isEmpty(fromUser) || StringUtils.isEmpty(toUser)) {
            return "用户没有钱包，请创建后重试";
        }
        //加载转账所需的凭证，用私钥
        Credentials credentials = Credentials.create(fromUser.getPrivateKey());
        try {
            TransactionReceipt transactionReceipt = Transfer.sendFunds(web3j, credentials, toUser.getAddress(), amount, Convert.Unit.ETHER).sendAsync().get();
            String hash = transactionReceipt.getTransactionHash();
            if ("".equals(hash) || "" == hash || null == hash) {
                log.info("账户余额不足");
                return "账户ETH余额不足";
            }
            log.info("transactionReceipt:{}", transactionReceipt);
            log.info("转账 {} 个ETH成功", amount);
            return "转账" + amount + "个ETH成功";
        } catch (Exception e) {
            log.info("转账 {} 个ETH失败：{}", amount, e);
        }
        return "转账" + amount + "个ETH失败";
    }

    /**
     * 余额支付
     *
     * @param transactionAmount 交易金额
     * @param payer             付款人
     * @param orderNumber       订单号
     * @param remarks           备注
     * @param createTime        交易时间
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage transferTokenWallet(long transactionAmount, String payer, String orderNumber, String remarks, String createTime) {
        User fromUser = userRepository.findByUserId(payer);
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        if (StringUtils.isEmpty(fromUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "用户没有钱包，请创建后重试");
        if (StringUtils.isEmpty(maskerUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有主账户钱包");
        //加载转账所需的凭证，用私钥
        Credentials credentials = Credentials.create(fromUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }
            //判断有余额才可以交易
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(fromUser.getAddress())).send().getValue();
            if (balanceOf.compareTo(new BigInteger(String.valueOf(transactionAmount))) == -1) {
                log.info("账户余额不足，无法进行交易");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "账户余额不足，无法进行交易");
            }

            //判断用户账户以特币是否充足
            BigInteger ETHAmount = web3j.ethGetBalance(fromUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            if (ETHAmount.compareTo(new BigInteger("10")) == -1) {
                //判断主账户以特币是否充足
                BigInteger ETHMasterAmount =
                        web3j.ethGetBalance(maskerUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
                if (ETHMasterAmount.compareTo(new BigInteger("10")) == -1) {
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以特币不足");
                }
                //沒有以特币默认充值5个以特币
                Credentials credentialsMasterAccount = Credentials.create(maskerUser.getPrivateKey());
                TransactionReceipt transferETH = Transfer.sendFunds(web3j, credentialsMasterAccount, fromUser.getAddress(),
                        BigDecimal.valueOf(50), Convert.Unit.ETHER).sendAsync().get();
                log.info("transferETH:{}", transferETH);
                if (StringUtils.isEmpty(transferETH.getTransactionHash()) || transferETH.getLogs().size() == 0) {
                    log.info("主账户以太币交易失败");
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以太币交易失败");
                }
            }

            //交易
            TransactionReceipt transactionReceipt = erc20NiceToken.transfer(new Address(maskerUser.getAddress()), new Uint256(transactionAmount)).sendAsync().get();
            log.info("transactionReceipt:{}", transactionReceipt);
            if (StringUtils.isEmpty(transactionReceipt.getTransactionHash()) || transactionReceipt.getLogs().size() == 0) {
                log.info("交易失败");
                //保存交易信息到数据库
                blockChainDao.saveTransactionRecord(payer, maskerUser.getAccountRemark(), orderNumber, transactionAmount, remarks, createTime,
                        transactionReceipt.toString(), 0);
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易失败");
            }

            //保存交易信息到数据库
            blockChainDao.saveTransactionRecord(payer, maskerUser.getAccountRemark(), orderNumber, transactionAmount, remarks, createTime,
                    transactionReceipt.toString(), 1);

            log.info("交易 {} 成功", transactionAmount);
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, "交易" + transactionAmount + "成功");
        } catch (Exception e) {
            log.info("交易 {} 异常：{}", transactionAmount, e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易" + transactionAmount + "异常", e);
        }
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
    @Override
    public ResponseMessage approveBalance(long amount, String toUserId, String operate, String createTime, String orderNumber) {
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        User toUser = userRepository.findByUserId(toUserId);
        if (StringUtils.isEmpty(toUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "用户没有钱包，请创建后重试");
        if (StringUtils.isEmpty(maskerUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有主账户钱包");
        //加载转账所需的凭证，用私钥
        Credentials credentials = Credentials.create(maskerUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }

            //判断主账户余额是否充足
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(maskerUser.getAddress())).send().getValue();
            if (balanceOf.compareTo(new BigInteger(String.valueOf(amount))) == -1) {
                log.info("主账户额度不足");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户额度不足");
            }

            //授信
            TransactionReceipt transactionReceipt = erc20NiceToken.approve(new Address(toUser.getAddress()), new Uint256(amount)).sendAsync().get();
            String hash = transactionReceipt.getTransactionHash();
            if ("".equals(hash) || "" == hash || null == hash) {
                log.info("账户 {} 给账户 {} 授信额度 {} 失败", maskerUser.getAddress(), toUser.getAddress(), amount);
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "授信额度" + amount + "失败");
            }
            log.info("账户 {} 给账户 {} 授信额度 {} 成功", maskerUser.getAddress(), toUser.getAddress(), amount);

            //保存授信记录
            blockChainDao.saveApproveRecord(maskerUser.getAccountRemark(), toUserId, amount, operate + "给" + toUserId + "授信",
                    createTime,
                    1, orderNumber);

            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, "授信额度" + amount + "成功");
        } catch (Exception e) {
            log.info("账户 {} 给账户 {} 授信额度 {} 失败", maskerUser.getAddress(), toUser.getAddress(), amount, e);
            //保存授信记录
            blockChainDao.saveApproveRecord(maskerUser.getAccountRemark(), toUserId, amount, operate + "给" + toUserId + "授信", createTime,
                    0, orderNumber);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "授信额度" + amount + "失败", e);
        }
    }

    /**
     * 查询授信额度
     *
     * @param toUserId 目标用户id
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage allowanceBalance(String toUserId) {
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        User toUser = userRepository.findByUserId(toUserId);
        if (StringUtils.isEmpty(toUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "用户没有钱包，请创建后重试");
        if (StringUtils.isEmpty(maskerUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有主账户钱包");
        //加载转账所需的凭证
        Credentials credentials = Credentials.create(maskerUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }
            Uint256 transactionReceipt = erc20NiceToken.allowance(new Address(maskerUser.getAddress()), new Address(toUser.getAddress())).sendAsync().get();
            log.info("查询 {} 账户给 {} 授信额度 {} 成功", maskerUser.getAddress(), toUser.getAddress(), transactionReceipt.getValue());
            Map map = new HashMap();
            map.put("balanceValue", transactionReceipt.getValue());
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, map, "查询授信额度成功");
        } catch (Exception e) {
            log.info("查询 {} 账户给 {} 授信额度失败", maskerUser.getAddress(), toUser.getAddress());
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "查询授信额度失败", e);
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
     * @param createTime  交易时间
     * @return
     * @Auther sunzx
     */
    @Override
    public ResponseMessage transferFromAllowance(long amount, String payer, String payee, String orderNumber, String remarks,
                                                 String createTime) {
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        User fromUser = userRepository.findByUserId(payer);
        User toUser = userRepository.findByUserId(payee);
        if (StringUtils.isEmpty(fromUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "支付人没有钱包，请创建后重试");
        if (StringUtils.isEmpty(toUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "收款人没有钱包，请创建后重试");
        if (StringUtils.isEmpty(maskerUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有主账户钱包");
        //加载转账所需的凭证
        Credentials credentials = Credentials.create(fromUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }

            //判断支付账户以特币是否充足
            BigInteger ETHAmount = web3j.ethGetBalance(fromUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            if (ETHAmount.compareTo(new BigInteger("10")) == -1) {
                //判断主账户以特币是否充足
                BigInteger ETHMasterAmount =
                        web3j.ethGetBalance(maskerUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
                if (ETHMasterAmount.compareTo(new BigInteger("10")) == -1) {
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以特币不足");
                }
                //沒有以特币默认充值5个以特币
                Credentials credentialsMasterAccount = Credentials.create(maskerUser.getPrivateKey());
                TransactionReceipt transferETH = Transfer.sendFunds(web3j, credentialsMasterAccount, fromUser.getAddress(),
                        BigDecimal.valueOf(50), Convert.Unit.ETHER).sendAsync().get();
                log.info("transferETH:{}", transferETH);
                if (StringUtils.isEmpty(transferETH.getTransactionHash()) || transferETH.getLogs().size() == 0) {
                    log.info("主账户以太币交易失败");
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以太币交易失败");
                }
            }

            //判断主账户余额是否充足
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(maskerUser.getAddress())).send().getValue();
            if (balanceOf.compareTo(new BigInteger(String.valueOf(amount))) == -1) {
                log.info("主账户额度不足");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户额度不足");
            }
            //授信交易
            TransactionReceipt transactionReceipt = erc20NiceToken.transferFrom(new Address(maskerUser.getAddress()), new Address(toUser.getAddress()), new Uint256(amount)).sendAsync().get();
            log.info("transactionReceipt:{}" + transactionReceipt);
            if (StringUtils.isEmpty(transactionReceipt.getTransactionHash()) || transactionReceipt.getLogs().size() == 0) {
                //保存授信额度支付记录
                blockChainDao.saveApproveTransactionRecord(payer, payee, orderNumber, amount, remarks,
                        createTime, transactionReceipt.toString(), 0);
                log.info("账户授信交易失败");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "账户授信交易失败");
            }

            //保存授信额度支付记录
            blockChainDao.saveApproveTransactionRecord(payer, payee, orderNumber, amount, remarks,
                    createTime, transactionReceipt.toString(), 1);

            log.info("授信转账 {} 成功", amount);
            return ResponseMessage.newOkInstance(ResponseMessage.STATUS_OK, "授信转账" + amount + "成功");
        } catch (Exception e) {
            log.info("授信转账 {} 异常：{}", amount, e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "授信转账" + amount + "异常", e);
        }
    }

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
    @Override
    public ResponseMessage distributionTransaction(long amount, String payee, String orderNumber, String remarks, String createTime) {
        SystemUser distributionUser = systemUserRepository.findByAccountRemark(erc20Properties.getDistributionAccount());
        User toUser = userRepository.findByUserId(payee);
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        if (StringUtils.isEmpty(distributionUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有分销账户钱包");
        if (StringUtils.isEmpty(toUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "收款人没有钱包");
        //加载转账所需的凭证
        Credentials credentials = Credentials.create(distributionUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }

            //判断分销账户以特币是否充足
            BigInteger ETHAmount = web3j.ethGetBalance(distributionUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            if (ETHAmount.compareTo(new BigInteger("10")) == -1) {
                //判断主账户以特币是否充足
                BigInteger ETHMasterAmount =
                        web3j.ethGetBalance(maskerUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
                if (ETHMasterAmount.compareTo(new BigInteger("10")) == -1) {
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以特币不足");
                }
                //沒有以特币默认充值5个以特币
                Credentials credentialsMasterAccount = Credentials.create(maskerUser.getPrivateKey());
                TransactionReceipt transferETH = Transfer.sendFunds(web3j, credentialsMasterAccount, distributionUser.getAddress(),
                        BigDecimal.valueOf(50), Convert.Unit.ETHER).sendAsync().get();
                log.info("transferETH:{}", transferETH);
                if (StringUtils.isEmpty(transferETH.getTransactionHash()) || transferETH.getLogs().size() == 0) {
                    log.info("主账户以太币交易失败");
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以太币交易失败");
                }
            }

            //判断分销账户余额是否充足
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(maskerUser.getAddress())).send().getValue();
            if (balanceOf.compareTo(new BigInteger(String.valueOf(amount))) == -1) {
                log.info("分销账户额度不足");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "分销账户额度不足");
            }

            //交易
            TransactionReceipt transactionReceipt = erc20NiceToken.transfer(new Address(toUser.getAddress()),
                    new Uint256(amount)).sendAsync().get();
            log.info("transactionReceipt:{}", transactionReceipt);
            if (StringUtils.isEmpty(transactionReceipt.getTransactionHash()) || transactionReceipt.getLogs().size() == 0) {
                log.info("交易失败");
                //保存交易信息到数据库
                blockChainDao.saveDistributionTransactionRecord(distributionUser.getAccountRemark(), payee, orderNumber,
                        amount, remarks, createTime, transactionReceipt.toString(), 0);
                log.info("交易 {} 成功", amount);
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易失败");
            }
            //保存交易信息到数据库
            blockChainDao.saveDistributionTransactionRecord(distributionUser.getAccountRemark(), payee, orderNumber,
                    amount, remarks, createTime, transactionReceipt.toString(), 1);
            log.info("交易 {} 成功", amount);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_OK, "交易成功");
        } catch (Exception e) {
            e.printStackTrace();
            log.info("交易 {} 异常 {}", amount, e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易异常", e);
        }
    }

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
    @Override
    public ResponseMessage workshopTransaction(long amount, String payer, String orderNumber, String remarks, String createTime) {
        SystemUser workshopUser = systemUserRepository.findByAccountRemark(erc20Properties.getWorkshopAccount());
        User fromUser = userRepository.findByUserId(payer);
        SystemUser maskerUser = systemUserRepository.findByAccountRemark(erc20Properties.getMasterAccount());
        if (StringUtils.isEmpty(workshopUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "没有修理厂账户钱包");
        if (StringUtils.isEmpty(fromUser))
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "付款人没有钱包");
        //加载所需凭证
        Credentials credentials = Credentials.create(fromUser.getPrivateKey());
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (!erc20NiceToken.isValid()) {
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "加载合约失败");
            }

            //判断修理厂用户账户以特币是否充足
            BigInteger ETHAmount = web3j.ethGetBalance(fromUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            if (ETHAmount.compareTo(new BigInteger("10")) == -1) {
                //判断主账户以特币是否充足
                BigInteger ETHMasterAmount =
                        web3j.ethGetBalance(maskerUser.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
                if (ETHMasterAmount.compareTo(new BigInteger("10")) == -1) {
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以特币不足");
                }
                //沒有以特币默认充值5个以特币
                Credentials credentialsMasterAccount = Credentials.create(maskerUser.getPrivateKey());
                TransactionReceipt transferETH = Transfer.sendFunds(web3j, credentialsMasterAccount, fromUser.getAddress(),
                        BigDecimal.valueOf(50), Convert.Unit.ETHER).sendAsync().get();
                log.info("transferETH:{}", transferETH);
                if (StringUtils.isEmpty(transferETH.getTransactionHash()) || transferETH.getLogs().size() == 0) {
                    log.info("主账户以太币交易失败");
                    return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "主账户以太币交易失败");
                }
            }

            //判断修理厂用户账户余额是否充足
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(fromUser.getAddress())).send().getValue();
            if (balanceOf.compareTo(new BigInteger(String.valueOf(amount))) == -1) {
                log.info("修理厂用户账户额度不足");
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "修理厂用户账户额度不足");
            }

            //交易
            TransactionReceipt transactionReceipt = erc20NiceToken.transfer(new Address(workshopUser.getAddress()),
                    new Uint256(amount)).sendAsync().get();
            log.info("transactionReceipt:{}", transactionReceipt);
            if (StringUtils.isEmpty(transactionReceipt.getTransactionHash()) || transactionReceipt.getLogs().size() == 0) {
                log.info("交易失败");
                //保存交易信息到数据库
                blockChainDao.saveWorkshopTransactionRecord(payer, workshopUser.getAccountRemark(), orderNumber,
                        amount, remarks, createTime, transactionReceipt.toString(), 0);
                log.info("交易 {} 失败", amount);
                return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易失败");
            }
            //保存交易信息到数据库
            blockChainDao.saveWorkshopTransactionRecord(payer, workshopUser.getAccountRemark(), orderNumber,
                    amount, remarks, createTime, transactionReceipt.toString(), 1);
            log.info("交易 {} 成功", amount);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_OK, "交易成功");

        } catch (Exception e) {
            e.printStackTrace();
            log.info("交易 {} 异常 {}", amount, e);
            return ResponseMessage.newErrorInstance(ResponseMessage.STATUS_ERROR, "交易异常", e);
        }
    }

}
