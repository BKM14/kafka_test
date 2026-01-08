package com.kafka.kafkatest.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kafka.kafkatest.producer.Producer;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class KafkaController {

    private final Producer producer;

    @PostMapping("/send")
    public String sendMessage(@RequestBody Object object) throws JsonProcessingException {
        producer.sendMessage("my-topic", object);
        return "Message sent: " + object.toString();
    }

}
