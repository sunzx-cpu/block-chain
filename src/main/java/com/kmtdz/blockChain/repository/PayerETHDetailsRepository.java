package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.PayerETHDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 付款账户以特币交易明细 mongodb数据操作接口
 *
 * @Author sunzx
 * @Date 2020/6/8 17:55
 * @Version 2.0
 */
@Repository
public interface PayerETHDetailsRepository extends MongoRepository<PayerETHDetails,Object> {
}
