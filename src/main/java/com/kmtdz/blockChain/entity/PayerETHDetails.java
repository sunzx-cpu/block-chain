package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * 付款账户以特币交易明细表
 *
 * @Author sunzx
 * @Date 2020/6/8 16:52
 * @Version 2.0
 */
@Data
@Document(collection = "bc_payer_ETH_details")
public class PayerETHDetails {
    //账户标识
    @Indexed(unique = false)
    private String accountNumber;
    //交易以特币（增加还是减少）
    private BigDecimal priceETH;
    //以特币
    private BigDecimal ETH;
    //创建时间
    private String createTime;
    //订单号
    @Indexed(unique = false)
    private String orderNumber;
    //备注
    private String remark;
}
