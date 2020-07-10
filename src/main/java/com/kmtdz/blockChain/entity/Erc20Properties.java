package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 获取配置文件参数实体类
 */
@Data
@Component
@ConfigurationProperties(prefix = "erc")
public class Erc20Properties {
    //智能合约地址
    private String contractAddress;
    //钱包存储地址
    private String keystorePath;
    //主账户
    private String masterAccount;
    //分销账户
    private String distributionAccount;
    //修理厂账户
    private String workshopAccount;
    //微信账户
    private String wxAccount;
    //提现账号 实际到账
    private String withdrawAccount;
    //提现账号 利润分成
    private String profitAccount;

}
