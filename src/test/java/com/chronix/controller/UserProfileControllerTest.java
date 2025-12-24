package com.chronix.controller;

import com.chronix.model.Job;
import com.chronix.service.JobSchedulerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobController.class)
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobSchedulerService userProfileService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testIngestUserProfile() throws Exception {
        Job userProfile = Job.builder()
                .userId("testUser")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .department("Test")
                .build();

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userProfile)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUserProfile() throws Exception {
        Job userProfile = Job.builder()
                .userId("testUser")
                .build();
        when(userProfileService.getUserProfile("testUser")).thenReturn(Optional.of(userProfile));

        mockMvc.perform(get("/api/users/testUser"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUserProfile_notFound() throws Exception {
        when(userProfileService.getUserProfile("testUser")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/testUser"))
                .andExpect(status().isNotFound());
    }
}
