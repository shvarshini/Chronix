package com.chronix.controller;

import com.chronix.model.Job;
import com.chronix.service.JobSchedulerService;

import lombok.Data;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobSchedulerService jobSchedulerService;

    public JobController(JobSchedulerService jobSchedulerService) {
        this.jobSchedulerService = jobSchedulerService;
    }

    @PostMapping
    public ResponseEntity<String> scheduleJob(@RequestBody JobRequest request) {
      Instant time =  request.getTriggerTime()!= null ? request.getTriggerTime(): Instant.now().plusSeconds(10);
     Job createdJob =jobSchedulerService.scheduleJob(request.getUrl(), request.getPayload(), time);
     return ResponseEntity.ok("Job scheduled with Id: " + createdJob.getJobId() + " at " + createdJob.getTriggerTime());
    }

   @Data
   public static class  JobRequest{
    private String url;
    private String payload;
    private Instant triggerTime;
   } 
}
