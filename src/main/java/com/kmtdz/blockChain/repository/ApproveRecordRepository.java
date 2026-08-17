package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.ApproveRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 授信额度记录 mongodb数据操作接口
 */
@Repository
public interface ApproveRecordRepository extends MongoRepository<ApproveRecord, Object> {
    //根据订单号查询
    public ApproveRecord findByOrderNumber(String oderNumber);
}
