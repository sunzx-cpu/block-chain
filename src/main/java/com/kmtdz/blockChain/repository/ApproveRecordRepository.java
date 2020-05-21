package com.kmtdz.blockChain.repository;

import com.kmtdz.blockChain.entity.ApproveRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApproveRecordRepository extends MongoRepository<ApproveRecord, Long> {
}
