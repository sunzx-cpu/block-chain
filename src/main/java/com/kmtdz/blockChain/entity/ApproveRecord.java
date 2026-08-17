package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 授信记录实体对象
 */
@Data
@Document(collection = "bc_approve_record")
public class ApproveRecord {
    //授信发起人
    @Indexed(unique = false)
    private String payer;
    //授信接收人
    @Indexed(unique = false)
    private String payee;
    //授信单号
    @Indexed(unique = true)
    private String orderNumber;
    //授信金额
    private long amount;
    //备注
    private String remarks;
    //授信时间
    private String createTime;
    //授信记录hash
    private String transactionReceipt;
}
