package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.PayeeETHDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 收款账户以特币交易明细 mongodb数据操作接口
 *
 * @author sunzx
 * @version 2.0
 * @date 2020/6/9 14:10
 */
@Repository
public interface PayeeETHDetailsRepository extends MongoRepository<PayeeETHDetails, Object> {
}
