package com.chronix.repository;
import com.chronix.model.Job;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRepository extends CassandraRepository<Job, UUID> {
    @Query("SELECT * FROM scheduled_jobs WHERE shard_id = ?0 AND trigger_time <= ?1")
    List<Job> findDueJobs(int shardId, Instant currentTime);
}
