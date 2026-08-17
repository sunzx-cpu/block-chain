package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.ApproveTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 授信额度交易记录 mongodb数据操作接口
 */
@Repository
public interface ApproveTransactionRecordRepository extends MongoRepository<ApproveTransactionRecord, Object> {
    //根据订单号查询
    public ApproveTransactionRecord findByOrderNumber(String oderNumber);
}
