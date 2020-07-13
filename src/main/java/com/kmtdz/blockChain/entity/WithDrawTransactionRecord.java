package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 提现交易记录实体对象
 */
@Data
@Document(collection = "bc_withDraw_transaction_record")
public class WithDrawTransactionRecord {
    //提现交易发起人
    @Indexed(unique = false)
    private String payer;
    //提现交易接收人
    @Indexed(unique = false)
    private String payee;
    //提现交易单号
    @Indexed(unique = true)
    private String orderNumber;
    //提现交易金额
    private long amount;
    //备注
    private String remarks;
    //提现交易时间
    private String createTime;
    //提现交易记录hash
    private String transactionReceipt;
    //提现交易状态(1->成功，0->失败)
    private int status;
}
