package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.SystemUser;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemUserRepository extends MongoRepository<SystemUser, Long> {
    //定义根据账户标识查询方法
    public SystemUser findByAccountRemark(String accountRemark);
}
