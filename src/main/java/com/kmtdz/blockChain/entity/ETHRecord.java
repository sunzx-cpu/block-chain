package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * 以特币交易记录实体对象
 */
@Data
@Document(collection = "bc_ETH_record")
public class ETHRecord {
    //付款人
    @Indexed(unique = false)
    private String payer;
    //收款人
    @Indexed(unique = false)
    private String payee;
    //订单号
    @Indexed(unique = true)
    private String orderNumber;
    //交易以特币
    private BigDecimal amount;
    //备注
    private String remarks;
    //交易时间
    private String createTime;
    //余额交易记录hash
    private String transactionReceipt;
}
