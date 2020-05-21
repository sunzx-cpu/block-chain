package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<User,Long> {

    //定义根据用户id查询方法
    public User findByUserId(String userId);
}
