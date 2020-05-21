package com.kmtdz.blockChain.service;

import com.kmtdz.blockChain.Erc20NiceToken;
import com.kmtdz.blockChain.entity.Erc20Properties;
import com.kmtdz.blockChain.entity.User;
import com.kmtdz.blockChain.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.*;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.admin.methods.response.PersonalUnlockAccount;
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
import java.util.Arrays;
import java.util.Collections;

import static org.web3j.tx.Contract.GAS_LIMIT;
import static org.web3j.tx.ManagedTransaction.GAS_PRICE;

@Slf4j
@Service
public class Erc20Service {

    @Autowired
    private Erc20Properties erc20Properties;
    @Autowired
    private Web3j web3j;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private Admin admin;

    /**
     * 创建钱包
     *
     * @param password 账户密码
     * @return
     */
    public String createETHWallet(String password) {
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

            //获取地址第一种方式: 通过私钥获取钱包
//        String privateKey = "";
//        Credentials credentials = Credentials.create(privateKey);
//        String address = credentials.getAddress();

            //获取地址第二种方式: 通过Keystore + 密码来获取
//        Credentials credentials = WalletUtils.loadCredentials("", file);
//        String address = credentials.getAddress();

            //获取地址第三种方式: 通过助记词+密码获取钱包
            Credentials credentials = WalletUtils.loadBip39Credentials(password, mnemonicList);
            String address = credentials.getAddress();

            ECKeyPair ecKeyPair = credentials.getEcKeyPair();
            //获取私钥
            String privateKey = ecKeyPair.getPrivateKey().toString(16);
            //获取公钥
            String publicKey = ecKeyPair.getPublicKey().toString(16);

            log.info("密码：{}", password);
            log.info("地址：{}", address);
            log.info("助记词：{}", mnemonicList);
            log.info("私钥：{}", privateKey);
            log.info("公钥：{}", publicKey);
            log.info("Keystore：{}", keystore.toString());

            User user = new User();
            user.setPassword(password);
            user.setAddress(address);
            user.setMnemonicList(mnemonicList);
            user.setPrivateKey(privateKey);
            user.setPublicKey(publicKey);
            user.setKeystore(keystore.toString());
            userRepository.save(user);

            return "创建钱包成功";
        } catch (Exception e) {
            log.info("创建钱包失败", e);
            return "创建钱包失败";
        }
    }

    /**
     * ETH代币转账（第一种方式）
     *
     * @param fromAddress 发送方地址
     * @param amount      金额
     * @param toAddress   接收者地址
     * @param privateKey  私钥
     * @return
     */
    /*public String transferETHWallet(String fromAddress, String amount, String toAddress, String privateKey) {
        try {
            //查询地址交易编号
            BigInteger nonce = web3j.ethGetTransactionCount(fromAddress, DefaultBlockParameterName.PENDING).send().getTransactionCount();
            BigInteger amountWei = Convert.toWei(amount, Convert.Unit.ETHER).toBigInteger();
            //签名交易
            RawTransaction rawTransaction = RawTransaction.createTransaction(nonce, GAS_PRICE, GAS_LIMIT, toAddress, amountWei, "");
            //加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create(privateKey);
            byte[] signMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
            //广播交易
            EthSendTransaction ethSendTransaction = web3j.ethSendRawTransaction(Numeric.toHexString(signMessage)).sendAsync().get();
            String hash = ethSendTransaction.getTransactionHash();
            log.info("ethSendTransaction:{}" + ethSendTransaction);
            if ("".equals(hash) || "" == hash || null == hash) {
                return "账户ETH代币余额不足";
            }
            return "转账ETH代币成功";
        } catch (Exception e) {
            log.info("转账ETH代币失败：{}", e);
            return "转账ETH代币失败";
        }
    }*/

    /**
     * ETH代币转账（第二种方式 推荐）
     *
     * @param amount      金额
     * @param toAddress   接收者地址
     * @param privateKey  私钥
     * @return
     */
    public String transferETHWallet(BigDecimal amount, String toAddress, String privateKey) {
        try {
            //加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create(privateKey);
            TransactionReceipt transactionReceipt = Transfer.sendFunds(web3j, credentials, toAddress, amount, Convert.Unit.ETHER).sendAsync().get();
            String hash = transactionReceipt.getTransactionHash();
            log.info("transactionReceipt:{}" + transactionReceipt);
            if ("".equals(hash) || "" == hash || null == hash) {
                return "账户ETH代币余额不足";
            }
            return "转账ETH代币成功";
        } catch (Exception e) {
            log.info("转账ETH代币失败：{}", e);
            return "转账ETH代币失败";
        }
    }

    /**
     * ETH token 转账（第一种方式）
     *
     * @param fromAddress 发送方地址
     * @param amount      金额
     * @param toAddress   接收者地址
     * @param privateKey  私钥
     * @return
     */
    /*public String transferTokenWallet(String fromAddress, String amount, String toAddress, String privateKey) {
        try {
            //代币合约地址
            String contractAddress = erc20Properties.getContractAddress();
            //查询地址交易编号
            BigInteger nonce = web3j.ethGetTransactionCount(fromAddress, DefaultBlockParameterName.PENDING).send().getTransactionCount();
            //加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create(privateKey);
            //封装转账交易
            Function function = new Function(
                    "transfer",
                    Arrays.<Type>asList(new Address(toAddress),
                            new Uint256(Long.parseLong(amount))),
                    Collections.<TypeReference<?>>emptyList());
            String data = FunctionEncoder.encode(function);
            //签名交易
            RawTransaction rawTransaction = RawTransaction.createTransaction(nonce, GAS_PRICE, GAS_LIMIT, contractAddress, data);
            byte[] signMessage = TransactionEncoder.signMessage(rawTransaction, credentials);
            //广播交易
            EthSendTransaction ethSendTransaction = web3j.ethSendRawTransaction(Numeric.toHexString(signMessage)).sendAsync().get();
            String hash = ethSendTransaction.getTransactionHash();
            log.info("ethSendTransaction:{}" + ethSendTransaction);
            if ("".equals(hash) || "" == hash || null == hash) {
                return "账户ETH余额不足";
            }
            return "转账ETH成功";
        } catch (Exception e) {
            log.info("转账ETH失败：{}", e);
            return "转账ETH失败";
        }
    }*/

    /**
     * ETH token 转账（第二种方式 推荐）
     *
     * @param amount      金额
     * @param toAddress   接收者地址
     * @param privateKey  私钥
     * @return
     */
    public String transferTokenWallet(BigInteger amount, String toAddress, String privateKey) {
        try {
            //加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create(privateKey);
            Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
            TransactionReceipt transactionReceipt = erc20NiceToken.transfer(new Address(toAddress), new Uint256(amount)).sendAsync().get();
            String hash = transactionReceipt.getTransactionHash();
            log.info("transactionReceipt:{}" + transactionReceipt);
            if ("".equals(hash) || "" == hash || null == hash) {
                return "账户ETH余额不足";
            }
            return "转账ETH成功";
        } catch (Exception e) {
            log.info("转账ETH失败：{}", e);
            return "转账ETH失败";
        }
    }

    /**
     * 查询账户ETH余额
     *
     * @param address
     * @return
     * @throws Exception
     */
    public BigInteger getBalanceOf(String address) {
        try {
            TransactionManager transactionManager = new ClientTransactionManager(web3j, address);
            Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, transactionManager, GAS_PRICE, GAS_LIMIT);
            BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(address)).send().getValue();
            log.info("【账户 {} 余额: {}】", address, balanceOf);
            return balanceOf;
        } catch (Exception e) {
            log.info("【查询账户 {} ETH余额失败】", address, e);
        }
        return null;
    }

    /**
     * 获取账户ETH代币余额
     *
     * @param address
     * @return
     */
    public BigInteger getBalanceOfBitCoin(String address) {
        try {
            BigInteger amountWei = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST).send().getBalance();
            return Convert.fromWei(String.valueOf(amountWei), Convert.Unit.ETHER).toBigInteger();
        } catch (IOException e) {
            log.info("【查询账户 {} ETH代币余额失败】", address, e);
        }
        return null;
    }

    /**
     * 账户间进行转账（该操作需要解锁账户）
     *
     * @param fromAddress
     * @param toAddress
     * @param amount
     * @param password
     * @return
     */
    public String transferAccount(String fromAddress, String toAddress, BigInteger amount, String password) {
        try {
            PersonalUnlockAccount personalUnlockAccount = admin.personalUnlockAccount(fromAddress, password).send();
            if (personalUnlockAccount.accountUnlocked()) {
                //登录账户
                TransactionManager transactionManagerA = new ClientTransactionManager(web3j, fromAddress);
                Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, transactionManagerA, GAS_PRICE, GAS_LIMIT);
                TransactionReceipt transferResult = erc20NiceToken.transfer(new Address(toAddress), new Uint256(amount)).send();
                if ("".equals(transferResult.getLogs()) || transferResult.getLogs().size() <= 0) {
                    log.info("【账户 {} 转账到账户 {} 失败】", fromAddress, toAddress);
                    return "转账失败";
                }
                log.info("【账户 {} 转账到账户 {} 成功】", fromAddress, toAddress);
                log.info("【返回参数 {}】", transferResult);
                return "转账成功";
            }
        } catch (Exception e) {
            log.info("【账户 {} 转账到账户 {} 失败】", fromAddress, toAddress, e);
        }
        return null;
    }

    /**
     * 授信额度
     * @param toAddress
     * @param amount
     * @param privateKey
     * @return
     */
    public String approveBalance(String toAddress, BigInteger amount, String privateKey) {
        //加载转账所需的凭证，用私钥
        Credentials credentials = Credentials.create(privateKey);
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (erc20NiceToken.isValid()) {
                TransactionReceipt transactionReceipt = erc20NiceToken.approve(new Address(toAddress), new Uint256(amount)).sendAsync().get();
                String hash = transactionReceipt.getTransactionHash();
                if ("".equals(hash) || "" == hash || null == hash) {
                    log.info("给账户 {} 授信额度 {} 失败", toAddress, amount);
                    return "授信额度失败";
                }
                log.info("给账户 {} 授信额度 {} 成功", toAddress, amount);
                return "授信额度成功";
            }
            return "加载合约失败";
        } catch (Exception e) {
            log.info("给账户 {} 授信额度 {} 失败", toAddress, amount, e);
            return "授信额度失败";
        }
    }

    /**
     * 查询授信额度
     * @param originalAddress
     * @param ownerAddress
     * @param privateKey
     * @return
     */
    public String allowanceBalance(String originalAddress, String ownerAddress, String privateKey) {
        //加载转账所需的凭证，用私钥
        Credentials credentials = Credentials.create(privateKey);
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        try {
            if (erc20NiceToken.isValid()) {
                Uint256 transactionReceipt = erc20NiceToken.allowance(new Address(originalAddress), new Address(ownerAddress)).sendAsync().get();
                log.info("查询 {} 账户给 {} 授信的额度成功 {}", originalAddress, ownerAddress, transactionReceipt.getValue());
                return String.valueOf(transactionReceipt.getValue());
            }
            return "加载合约失败";
        } catch (Exception e) {
            log.info("查询 {} 账户给 {} 授信的额度失败", originalAddress, ownerAddress);
            return "查询授信的额度失败";
        }
    }

    /**
     * 授信额度转账
     * @param amount
     * @param fromAddress
     * @param toAddress
     * @param privateKey
     * @return
     */
    public String transferFromAllowance(BigInteger amount, String fromAddress, String toAddress, String privateKey) {
        try {
            //加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create(privateKey);
            Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
            TransactionReceipt transactionReceipt = erc20NiceToken.transferFrom(new Address(fromAddress), new Address(toAddress), new Uint256(amount)).sendAsync().get();
            String hash = transactionReceipt.getTransactionHash();
            log.info("transactionReceipt:{}" + transactionReceipt);
            if ("".equals(hash) || "" == hash || null == hash) {
                return "账户授信余额不足";
            }
            return "授信转账成功";
        } catch (Exception e) {
            log.info("授信转账失败：{}", e);
            return "授信转账失败";
        }
    }
}
