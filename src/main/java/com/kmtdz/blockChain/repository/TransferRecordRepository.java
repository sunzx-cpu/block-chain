package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.TransferRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 转账记录 mongodb数据操作接口
 */
@Repository
public interface TransferRecordRepository extends MongoRepository<TransferRecord, Object> {
    //根据订单号查询
    public TransferRecord findByOrderNumber(String orderNumber);
}
