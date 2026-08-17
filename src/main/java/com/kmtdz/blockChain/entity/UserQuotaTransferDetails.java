package com.kmtdz.blockChain.entity;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * 用户账户额度交易明细表
 *
 * @author sunzx
 * @version 2.0
 * @date 2020/6/9 14:04
 */
@Data
@Document(collection = "bc_user_quota_transfer_details")
public class UserQuotaTransferDetails {
    //用户id
    @Indexed(unique = false)
    private String userId;
    //交易额度（增加还是减少）
    private BigDecimal priceQuota;
    //额度
    private BigDecimal quota;
    //创建时间
    private String createTime;
    //订单号
    @Indexed(unique = false)
    private String orderNumber;
    //备注
    private String remark;
}
