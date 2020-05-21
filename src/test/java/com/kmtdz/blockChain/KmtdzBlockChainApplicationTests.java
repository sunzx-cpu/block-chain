package com.kmtdz.blockChain;

import com.kmtdz.blockChain.entity.User;
import com.kmtdz.blockChain.repository.UserRepository;
import com.kmtdz.blockChain.util.ToolsUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.web3j.crypto.CipherException;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.WalletUtils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/*@RunWith(SpringRunner.class)
@SpringBootTest*/
public class KmtdzBlockChainApplicationTests {

    /*@Autowired
    UserRepository userRepository;
    @Autowired
    ToolsUtil toolsUtil;

    @Test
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
    }

    @Test
    public void base64Test() {
        String str = "123";
        Map<String, Object> map = toolsUtil.base64Encode(str);
        System.out.println(map.get("result"));
        System.out.println(map.get("salt"));
        String data = toolsUtil.base64Decode(map.get("result").toString(), map.get("salt").toString());
        System.out.println(data);
    }*/

}
