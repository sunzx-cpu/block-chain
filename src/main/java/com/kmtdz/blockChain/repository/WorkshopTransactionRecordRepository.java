package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.WorkshopTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkshopTransactionRecordRepository extends MongoRepository<WorkshopTransactionRecord, Long> {
    //根据订单查询
    public WorkshopTransactionRecord findByOrderNumber(String orderNumber);
}
