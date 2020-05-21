package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.TransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRecordRepository extends MongoRepository<TransactionRecord, Long> {
}
