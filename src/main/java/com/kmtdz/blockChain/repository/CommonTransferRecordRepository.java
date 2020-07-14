package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.CommonTransferRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommonTransferRecordRepository extends MongoRepository<CommonTransferRecord, Long> {
    //根据订单号查询
    public CommonTransferRecord findByOrderNumber(String orderNumber);
}
