package com.chronix.service;

import com.chronix.model.Job;
import com.chronix.repository.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserProfileServiceTest {

    @Mock
    private JobRepository userProfileRepository;

    @InjectMocks
    private JobSchedulerService userProfileService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testIngestUserProfile() {
        Job userProfile = Job.builder()
                .userId("testUser")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .department("Test")
                .build();

        userProfileService.ingestUserProfile(userProfile);

        verify(userProfileRepository, times(1)).save(userProfile);
    }

    @Test
    void testIngestUserProfile_nullUserId() {
        Job userProfile = Job.builder().userId(null).build();
        assertThrows(IllegalArgumentException.class, () -> userProfileService.ingestUserProfile(userProfile));
    }

    @Test
    void testGetUserProfile() {
        Job userProfile = Job.builder()
                .userId("testUser")
                .build();
        when(userProfileRepository.findById("testUser")).thenReturn(Optional.of(userProfile));

        Optional<Job> result = userProfileService.getUserProfile("testUser");

        assertTrue(result.isPresent());
        assertEquals("testUser", result.get().getUserId());
    }

    @Test
    void testGetUserProfile_notFound() {
        when(userProfileRepository.findById("testUser")).thenReturn(Optional.empty());

        Optional<Job> result = userProfileService.getUserProfile("testUser");

        assertFalse(result.isPresent());
    }
}
