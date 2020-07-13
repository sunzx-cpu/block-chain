package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.WithDrawTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WithDrawTransactionRecordRepository extends MongoRepository<WithDrawTransactionRecord, Long> {
    //根据订单查询
    public WithDrawTransactionRecord findByOrderNumber(String orderNumber);
}
