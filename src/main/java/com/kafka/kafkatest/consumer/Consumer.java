package com.kafka.kafkatest.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kafka.kafkatest.dto.UserInfoDto;
import com.kafka.kafkatest.model.User;
import com.kafka.kafkatest.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@AllArgsConstructor
public class Consumer {

    private final ObjectMapper objectMapper;
    private final UserService userService;

    @KafkaListener(
            topics = "my-topic",
            groupId = "my-group-id"
    )
    public void consume(String event) throws JsonProcessingException {
        UserInfoDto record = objectMapper.readValue(event, UserInfoDto.class);
        User user = userInfoToUser(record);
        userService.createUser(user);
        log.info("Successfully saved user to db");
    }

    private User userInfoToUser(UserInfoDto userInfoDto) {
        return User.builder()
                .name(userInfoDto.getName())
                .company(userInfoDto.getCompany())
                .build();
    }


}
