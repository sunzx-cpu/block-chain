package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * 付款账户转账交易明细表
 *
 * @author sunzx
 * @version 2.0
 * @date 2020/6/15 10:55
 */
@Data
@Document(collection = "bc_payer_transfer_details")
public class PayerTransferDetails {
    //账户标识
    @Indexed(unique = false)
    private String accountNumber;
    //交易余额（增加还是减少）
    private BigDecimal priceBalance;
    //余额
    private BigDecimal balance;
    //创建时间
    private String createTime;
    //订单号
    @Indexed(unique = false)
    private String orderNumber;
    //备注
    private String remark;
}
