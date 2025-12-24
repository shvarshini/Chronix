package com.chronix.model;


import java.time.Instant;
import java.util.UUID;

import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("scheduled_jobs")
public class Job {
    @PrimaryKeyColumn (name = "shard_id" , type = PrimaryKeyType.PARTITIONED)
    @Builder.Default
    private int shardId =1;
    @PrimaryKeyColumn (name = "trigger_time", type  = PrimaryKeyType.CLUSTERED)
    private Instant triggerTime;
    @PrimaryKeyColumn (name =  "job_id", type = PrimaryKeyType.CLUSTERED)
    private UUID jobId;
    
    private String url;
    private String payload;
    private String status;
   
}
