package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.request.CreateUserRequest;
import com.lezki.activity_tracker.exception.DuplicateEmailException;
import com.lezki.activity_tracker.mapper.UserMapper;
import com.lezki.activity_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_whenEmailAlreadyExists_throwsDuplicateEmailException() {
        CreateUserRequest request = new CreateUserRequest(
                "Ahmet Yilmaz",
                "ahmet@example.com",
                2200,
                10000
        );

        when(userRepository.existsByEmailIgnoreCase("ahmet@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("ahmet@example.com");

        verify(userRepository, never()).save(any());
    }
}
