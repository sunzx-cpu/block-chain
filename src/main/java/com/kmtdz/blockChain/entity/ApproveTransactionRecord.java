package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 授信支付记录实体对象
 */
@Data
@Document(collection = "bc_approve_transaction_record")
public class ApproveTransactionRecord {
    //授信支付支付人
    @Indexed(unique = false)
    private String payer;
    //授信支付收款人
    @Indexed(unique = false)
    private String payee;
    //授信支付金额
    private long amount;
    //订单号
    @Indexed(unique = true)
    private String orderNumber;
    //备注
    private String remarks;
    //授信支付时间
    private String createTime;
    //授信交易记录hash
    private String transactionReceipt;
    //授信支付状态(1->成功，0->失败)
    private int status;
}
