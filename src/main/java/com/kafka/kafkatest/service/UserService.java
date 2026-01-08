package com.kafka.kafkatest.service;

import com.kafka.kafkatest.model.User;
import com.kafka.kafkatest.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(User user) {
        return userRepository.save(user);
    }

}
