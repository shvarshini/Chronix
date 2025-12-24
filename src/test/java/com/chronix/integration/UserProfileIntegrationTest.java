package com.chronix.integration;

import com.chronix.model.Job;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.CassandraContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserProfileIntegrationTest {

    @Container
    static final CassandraContainer<?> cassandra = new CassandraContainer<>("cassandra:latest");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.cassandra.contact-points", cassandra::getContactPoint);
        registry.add("spring.data.cassandra.port", () -> cassandra.getMappedPort(9042));
        registry.add("spring.data.cassandra.keyspace-name", () -> "chronix");
        registry.add("spring.data.cassandra.local-datacenter", cassandra::getLocalDatacenter);
        registry.add("spring.data.cassandra.schema-action", () -> "CREATE_IF_NOT_EXISTS");
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testIngestAndGetUserProfile() {
        // Ingest
        Job userProfile = Job.builder()
                .userId("testUser")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .department("Test")
                .build();

        ResponseEntity<String> ingestResponse = restTemplate.postForEntity("/api/users", userProfile, String.class);
        assertThat(ingestResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Retrieve
        ResponseEntity<Job> getResponse = restTemplate.getForEntity("/api/users/testUser", Job.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getUserId()).isEqualTo("testUser");
    }
}
