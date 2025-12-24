CREATE KEYSPACE IF NOT EXISTS chronix WITH REPLICATION = { 'class' : 'SimpleStrategy', 'replication_factor' : 1 };

USE chronix;

CREATE TABLE IF NOT EXISTS scheduled_jobs (
   shard_id int,
   trigger_time timestamp,
   job_id uuid,
   url text,
   payload text,
   status text,
   primary key ((shard_id), trigger_time, job_id)

);