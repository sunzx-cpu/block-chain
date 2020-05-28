package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.DistributionTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DistributionTransactionRecordRepository extends MongoRepository<DistributionTransactionRecord, Long> {
    //根据订单查询
    public DistributionTransactionRecord findByOrderNumber(String orderNumber);
}
