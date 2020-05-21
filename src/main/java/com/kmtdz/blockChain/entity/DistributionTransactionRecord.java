package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 分销交易记录实体对象
 */
@Data
@Document(collection = "bc_distribution_transaction_record")
public class DistributionTransactionRecord {
    //分销交易发起人
    @Indexed(unique = false)
    private String payer;
    //分销交易接收人
    @Indexed(unique = false)
    private String payee;
    //分销交易单号
    @Indexed(unique = true)
    private String orderNumber;
    //分销交易金额
    private long amount;
    //备注
    private String remarks;
    //分销交易时间
    private String createTime;
    //分销交易记录hash
    private String transactionReceipt;
    //分销交易状态(1->成功，0->失败)
    private int status;
}
