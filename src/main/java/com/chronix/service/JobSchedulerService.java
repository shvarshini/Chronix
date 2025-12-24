package com.chronix.service;

import com.chronix.model.Job;
import com.chronix.repository.JobRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JobSchedulerService {

    private final JobRepository jobRepository;
    private final RestTemplate restTemplate;

    public JobSchedulerService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
        this.restTemplate = new RestTemplate();
    }

    @Scheduled(fixedDelay = 5000)
    public void processJobs(){
       System.out.println("Checking for jobs due at: "+ Instant.now());
       
       List<Job> dueJobs =jobRepository.findDueJobs(1,Instant.now() );
       if(dueJobs.isEmpty()){
        return;
       }

       System.out.println("Found" + dueJobs.size() + " jobs to execute.");

       for(Job job: dueJobs){
        try{
            executeHttpCall(job);
            jobRepository.delete(job);
            System.out.println("Job " + job.getJobId() + " executed and removed successfully");
        } catch(Exception e){
            System.err.println("Failed to execute job " + job.getJobId() + ": " + e.getMessage());
        }
       }

    }
    private void executeHttpCall(Job job){
        
        System.out.println("Calling URL: " + job.getUrl() + " with payload: " + job.getPayload());

        restTemplate.postForEntity(job.getUrl(), job.getPayload(), String.class);
       }

    public Job scheduleJob(String url, String payload,Instant triggerTime){
        Job job = Job.builder().shardId(1).jobId(UUID.randomUUID()).triggerTime(triggerTime).url(url).payload(payload).status("PENDING").build();
        return jobRepository.save(job);
    }
}
