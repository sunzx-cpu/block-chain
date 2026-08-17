package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.ETHRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 以特币记录 mongodb数据操作接口
 */
@Repository
public interface ETHRecordRepository extends MongoRepository<ETHRecord, Object> {
    //根据订单号查询
    public ETHRecord findByOrderNumber(String orderNumber);
}
