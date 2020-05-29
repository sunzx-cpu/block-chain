package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 微信交易记录实体对象
 */
@Data
@Document(collection = "bc_wx_transaction_record")
public class WxTransactionRecord {
    //微信交易发起人
    @Indexed(unique = false)
    private String payer;
    //微信交易接收人
    @Indexed(unique = false)
    private String payee;
    //微信交易单号
    @Indexed(unique = true)
    private String orderNumber;
    //微信交易金额
    private long amount;
    //备注
    private String remarks;
    //微信交易时间
    private String createTime;
    //微信交易记录hash
    private String transactionReceipt;
    //微信交易状态(1->成功，0->失败)
    private int status;
}
