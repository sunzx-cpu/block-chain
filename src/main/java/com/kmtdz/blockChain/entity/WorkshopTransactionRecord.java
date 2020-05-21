package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 修理厂交易记录实体对象
 */
@Data
@Document(collection = "bc_workshop_transaction_record")
public class WorkshopTransactionRecord {
    //修理厂交易支付人
    @Indexed(unique = false)
    private String payer;
    //修理厂交易收款人
    @Indexed(unique = false)
    private String payee;
    //修理厂交易单号
    @Indexed(unique = true)
    private String orderNumber;
    //修理厂交易金额
    private long amount;
    //备注
    private String remarks;
    //修理厂交易时间
    private String createTime;
    //修理厂交易记录hash
    private String transactionReceipt;
    //修理厂交易状态(1->成功，0->失败)
    private int status;
}
