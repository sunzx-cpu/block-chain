package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.PayerTransferDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 付款账户转账交易明细 mongodb数据操作接口
 *
 * @Author sunzx
 * @Date 2020/6/8 17:55
 * @Version 2.0
 */
@Repository
public interface PayerTransferDetailsRepository extends MongoRepository<PayerTransferDetails,Object> {
}
