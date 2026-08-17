package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.Account;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * 账户记录 mongodb数据操作接口
 */
@Repository
public interface AccountRepository extends MongoRepository<Account,Object> {

    //定义根据用户id查询方法
    public Account findByAccountNumber(String accountNumber);
}
