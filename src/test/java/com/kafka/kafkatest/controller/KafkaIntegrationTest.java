package com.kafka.kafkatest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kafka.kafkatest.dto.UserInfoDto;
import com.kafka.kafkatest.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@Testcontainers
@DirtiesContext
@AutoConfigureMockMvc
@AllArgsConstructor
public class KafkaIntegrationTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    @Container
    static KafkaContainer kafkaContainer = new KafkaContainer("apache/kafka:4.1.1");

    @Container
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:15")
            .withPassword("password")
            .withDatabaseName("kafka");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry dynamicPropertyRegistry) {
        postgreSQLContainer.getDatabaseName()
        dynamicPropertyRegistry.add("kafka.bootstrap.servers.config", kafkaContainer::getBootstrapServers);
    }

    @Test
    public void testThatConsumerReceivesMessage() throws Exception {
        UserInfoDto user = UserInfoDto
                .builder()
                .name("John Doe")
                .company("Random Company")
                .build();

        String userJson = objectMapper.writeValueAsString(user);

        mockMvc.perform(
                post("/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson));

        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
                    assertTrue(
                            userRepository.existsByName(user.getName())
                    );
                });
    }
}
