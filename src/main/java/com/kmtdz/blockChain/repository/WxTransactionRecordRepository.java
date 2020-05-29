package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.DistributionTransactionRecord;
import com.kmtdz.blockChain.entity.WxTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WxTransactionRecordRepository extends MongoRepository<WxTransactionRecord, Long> {
    //根据订单查询
    public WxTransactionRecord findByOrderNumber(String orderNumber);
}
