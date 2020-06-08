package com.kmtdz.blockChain;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.kmtdz.blockChain.repository.UserRepository;
import com.kmtdz.blockChain.service.BlockChainService;
import com.kmtdz.blockChain.service.impl.BlockChainServiceImpl;
import com.kmtdz.blockChain.util.ToolsUtil;
import org.junit.Test;
import org.junit.runner.Result;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.web3j.crypto.CipherException;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.WalletUtils;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/*@RunWith(SpringRunner.class)
@SpringBootTest*/
public class KmtdzBlockChainApplicationTests {

    @Autowired
    UserRepository userRepository;
    @Autowired
    ToolsUtil toolsUtil;
//    @Autowired
//    DataSource dataSource;
    @Autowired
    BlockChainService blockChainService;

    /*@Test
    public void loadWalletInfo() {
        String password = "12345";
        String path = "D:/developWorkSpace/blockChainWorkSpace/eth-private/data0/keystore/UTC--2020-05-13T02-42-03.402000000Z--716088f9d51d6bce92c05fa6d73ae63e09cb87e8.json";
        File file = new File(path);
        try {
            Credentials credentials = WalletUtils.loadCredentials(password, file);
            ECKeyPair ecKeyPair = credentials.getEcKeyPair();
            String privateKey = ecKeyPair.getPrivateKey().toString(16);
            String publicKey = ecKeyPair.getPublicKey().toString(16);

            Credentials credentials1 = Credentials.create(privateKey);
            String address = credentials1.getAddress();

            System.out.println("privateKey：" + privateKey);
            System.out.println("publicKey：" + publicKey);
            System.out.println("address：" + address);

            *//*User user = new User();
            user.setPassword(password);
            user.setPublicKey(publicKey);
            user.setPrivateKey(privateKey);
            user.setAddress(address);
            user.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            userRepository.save(user);*//*
        } catch (IOException e) {
            e.printStackTrace();
        } catch (CipherException e) {
            e.printStackTrace();
        }
    }**/

   /* @Test
    public void base64Test() {
        String str = "1";
        Map<String, Object> map = toolsUtil.base64Encode(str);
        System.out.println(map.get("result"));
        System.out.println(map.get("salt"));
        String data = toolsUtil.base64Decode(map.get("result").toString(), map.get("salt").toString());
        System.out.println(data);
    }*/

    /*@Test
    public void addUsersAccount() throws SQLException {
        List<Map<String, Object>> list = null;
        Connection connect = null;
        PreparedStatement pre = null;
        ResultSet result = null;
        try {
            connect = dataSource.getConnection();
            pre = connect.prepareStatement("select * from tb_user where id <> 1 and id <> 23 and id <> 49");
            result = pre.executeQuery();
            list = new ArrayList<>();
            while (result.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", result.getObject("id"));
                list.add(map);
            }
            createWallet(list);
            if (result != null) result.close();
            if (pre != null) pre.close();
            if (connect != null) connect.close();
        } catch (SQLException e) {
            e.printStackTrace();
            result.close();
            pre.close();
            connect.close();
        }
    }

    public void createWallet(List<Map<String, Object>> list) {
        for (Map<String, Object> maps : list) {
            blockChainService.createETHWallet("123456", String.valueOf(maps.get("id")));
        }
    }*/

    /*@Test
    public void wxTransfer() {
        blockChainService.wxTransaction(100,"72", "WX20200607045f7f7d02d8","微信支付", "2020-06-07 15:41:02");
    }*/
}
