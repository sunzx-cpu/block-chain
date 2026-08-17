package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.UserQuotaTransferDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 用户账户额度交易明细 mongodb数据操作接口
 *
 * @author sunzx
 * @version 2.0
 * @date 2020/6/9 14:11
 */
@Repository
public interface UserQuotaTransferDetailsRepository extends MongoRepository<UserQuotaTransferDetails, Object> {
}
