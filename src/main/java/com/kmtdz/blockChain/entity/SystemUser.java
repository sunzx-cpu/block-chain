package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 系统钱包实体对象
 */

@Data
@Document(collection = "bc_system_user")
public class SystemUser {
    //密码
    private String password;
    //创建时间
    private String createTime;
    //钱包地址
    @Indexed(unique = true)
    private String address;
    //助记词
    private String mnemonicList;
    //私钥
    @Indexed(unique = true)
    private String privateKey;
    //公钥
    private String publicKey;
    //keystore
    private String Keystore;
    //账户标识
    @Indexed(unique = true)
    private String accountRemark;
    //钱包状态（true->生效 false->失效）
    private boolean status = Boolean.TRUE;
}
