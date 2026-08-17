package com.kmtdz.blockChain.service;

import com.google.common.collect.Maps;
import com.kmtdz.blockChain.Erc20NiceToken;
import com.kmtdz.blockChain.dao.BlockChainDao;
import com.kmtdz.blockChain.entity.Account;
import com.kmtdz.blockChain.entity.Erc20Properties;
import com.kmtdz.blockChain.entity.ResponseMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.beans.BeanMap;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.web3j.abi.datatypes.Address;
import org.web3j.crypto.*;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.exceptions.TransactionException;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.web3j.tx.Contract.GAS_LIMIT;
import static org.web3j.tx.ManagedTransaction.GAS_PRICE;

/**
 * @Author sunzx
 * @Date 2020/5/29 22:38
 * @Version 1.0
 */
@Slf4j
@Service
public class ExtractCommonService {
    @Autowired
    private Erc20Properties erc20Properties;
    @Autowired
    private Web3j web3j;
    @Autowired
    private BlockChainDao blockChainDao;

    /**
     * 加载合约
     *
     * @param address
     * @return
     * @Author sunzx
     */
    public Erc20NiceToken loadContract(String address) {
        TransactionManager transactionManager = new ClientTransactionManager(web3j, address);
        return Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, transactionManager, GAS_PRICE, GAS_LIMIT);
    }

    /**
     * 创建钱包
     *
     * @param password
     * @return
     * @throws CipherException
     * @throws IOException
     * @Author sunzx
     */
    public Map<String, String> createWallet(String password) throws CipherException, IOException {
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

        Map<String, String> map = new HashMap<>();
        map.put("address", address);
        map.put("mnemonicList", mnemonicList);
        map.put("privateKey", privateKey);
        map.put("publicKey", publicKey);
        map.put("keystore", keystore.toString());
        return map;
    }

    /**
     * 判断合约是否加载成功
     *
     * @param erc20NiceToken
     * @return
     * @throws IOException
     * @Author sunzx
     */
    public ResponseMessage isContract(Erc20NiceToken erc20NiceToken) throws IOException {
        if (!erc20NiceToken.isValid()) {
            log.info("【加载合约失败】");
            return ResponseMessage.newAcceptInstance("加载合约失败");
        }
        return null;
    }

    /**
     * 判断是否有交易失败记录
     *
     * @param object 调用的对象本身
     * @return
     * @Author sunzx
     */
    /*public ResponseMessage isTransactionFailed(Object object) {
        if (object != null) {
            Map<String, Object> map = beanToMap(object);
            if (Integer.parseInt(map.get("status").toString()) == 0) {
                log.info("该条是交易失败记录，请处理,订单号：{}", map.get("orderNumber").toString());
                return ResponseMessage.newAcceptInstance("该条是交易失败记录，请处理，订单号：" + map.get("payer").toString() + "", map.get("payer").toString(), map.get("payee").toString());
            }
            log.info("已存在交易记录");
            return ResponseMessage.newAcceptInstance("已存在交易记录", map.get("payer").toString(), map.get("payee").toString());
        }
        return null;
    }*/

    /**
     * 用私钥加载转账所需的凭证
     *
     * @param privateKey 私钥
     * @return
     * @Author sunzx
     */
    public Erc20NiceToken loadEvidence(String privateKey) {
        Credentials credentials = Credentials.create(privateKey);
        Erc20NiceToken erc20NiceToken = Erc20NiceToken.load(erc20Properties.getContractAddress(), web3j, credentials, GAS_PRICE, GAS_LIMIT);
        return erc20NiceToken;
    }

    /**
     * 判断付款账户余额是否充足
     *
     * @param erc20NiceToken 合约对象
     * @param address        账户地址
     * @param amount         付款金额
     * @return
     * @throws Exception
     */
    public ResponseMessage isPayBalance(Erc20NiceToken erc20NiceToken, String address, long amount) throws Exception {
        BigInteger balanceOf = erc20NiceToken.balanceOf(new Address(address)).send().getValue();
        if (balanceOf.compareTo(new BigInteger(String.valueOf(amount))) == -1) {
            log.info("【付款账户额度不足】");
            return ResponseMessage.newAcceptInstance("付款账户额度不足");
        }
        return null;
    }

    /**
     * 判断付款账户以特币是否充足，不足进行充值
     *
     * @param payeeAccount 收款账户对象
     * @param orderNumber  订单号
     * @param remarks      备注
     * @return
     * @throws InterruptedException
     * @throws TransactionException
     * @throws IOException
     * @throws ExecutionException
     * @Author sunzx
     */
    public ResponseMessage isPayEnoughOfETH(Account payeeAccount, String orderNumber, String remarks) throws InterruptedException, TransactionException, IOException, ExecutionException {
        //判断付款账户是否有以特币
        BigInteger ETHAmount = web3j.ethGetBalance(payeeAccount.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
        if (ETHAmount.compareTo(new BigInteger("10")) == -1) {
            //判断主账户以特币是否充足
            Account masterAccount = blockChainDao.findByAccountNumber(erc20Properties.getMasterAccount());
            BigInteger ETHMasterAmount =
                    web3j.ethGetBalance(masterAccount.getAddress(), DefaultBlockParameterName.LATEST).send().getBalance();
            if (ETHMasterAmount.compareTo(new BigInteger("10")) == -1) {
                return ResponseMessage.newAcceptInstance("主账户以特币不足");
            }

            // 交易前主账户以特币余额
            BigDecimal mainETH = new BigDecimal(ETHMasterAmount);
            // 交易前收款账户以特币余额
            BigDecimal payeeETH = new BigDecimal(ETHAmount);

            //沒有以特币默认充值5个以特币
            BigDecimal ETH = new BigDecimal(50);
            Credentials credentialsMasterAccount = Credentials.create(masterAccount.getPrivateKey());
            TransactionReceipt transferETH = Transfer.sendFunds(web3j, credentialsMasterAccount, payeeAccount.getAddress(), ETH, Convert.Unit.ETHER).sendAsync().get();
            log.info("transferETH:{}", transferETH);
            String hash = transferETH.getTransactionHash();
            if ("".equals(hash) || "" == hash || null == hash) {
                log.info("主账户以太币交易失败");
                return ResponseMessage.newErrorInstance("主账户以太币交易失败");
            }
            //保存主账户以特币交易明细
            blockChainDao.savePayerETHDetailsDeduct(masterAccount.getAccountNumber(), ETH, mainETH, timeConversion(), orderNumber, remarks);
            //保存收款账户以特币明细
            blockChainDao.savePayeeETHDetailsCredit(payeeAccount.getAccountNumber(), ETH, payeeETH, timeConversion(), orderNumber, remarks);
        }
        return null;
    }

    /**
     * 判断交易是否成功
     *
     * @param transactionReceipt
     * @return
     * @author sunzx
     */
    public ResponseMessage isTransactionReceipt(TransactionReceipt transactionReceipt) {
        log.info("transactionReceipt:{}", transactionReceipt);
        if (StringUtils.isEmpty(transactionReceipt.getTransactionHash()) || transactionReceipt.getLogs().size() == 0) {
            log.info("【交易失败】");
            return ResponseMessage.newErrorInstance("交易失败");
        }
        return null;
    }

    /**
     * 判断交易Hash是否成功
     *
     * @param transactionReceipt
     * @return
     * @author sunzx
     */
    public ResponseMessage isTransactionHash(TransactionReceipt transactionReceipt) {
        String hash = transactionReceipt.getTransactionHash();
        log.info("hash:{}", hash);
        if ("".equals(hash) || "" == hash || null == hash) {
            log.info("【交易失败】");
            return ResponseMessage.newErrorInstance("交易失败");
        }
        return null;
    }

    /**
     * 将对象里转化成Map
     *
     * @param bean 调用对象
     * @param <T>  泛型
     * @return
     * @Author sunzx
     */
    public static <T> Map<String, Object> beanToMap(T bean) {
        Map<String, Object> map = Maps.newHashMap();
        if (bean != null) {
            BeanMap beanMap = BeanMap.create(bean);
            for (Object key : beanMap.keySet()) {
                map.put(key + "", beanMap.get(key));
            }
        }
        return map;
    }

    /**
     * 转换当前时间为字符串
     *
     * @return
     */
    public static String timeConversion() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    /**
     * UUID生成订单号
     *
     * @return
     */
    public static String getSnID() {
        String result[] = UUID.randomUUID().toString().split("-");
        return new SimpleDateFormat("yyyyMMdd").format(new Date()) + result[result.length - 1];
    }

}
