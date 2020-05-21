package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.ApproveTransactionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApproveTransactionRecordRepository extends MongoRepository<ApproveTransactionRecord, Long> {
}
