package com.example.springbootmvcexample.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.springbootmvcexample.exception.EmailAlreadyExistsException;
import com.example.springbootmvcexample.model.User;
import com.example.springbootmvcexample.repository.UserRepository;

@ExtendWith (MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserService userService;

    @Test 
    void signup_duplicateEmail_throwsEmailAlreadyExistsException() {
        // Arrange
        User user = new User();
        user.setEmail("taken@example.com");
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> userService.signup(user));
        verify(userRepository, never()).save(any());
    }

    @Test 
    void signup_clientSuppliedId_isIgnored() {
        // Arrange
        User user = new User();
        user.setId(1L); // client-supplied ID
        user.setEmail("new@example.com");
        user.setPassword("plain");
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.signup(user);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertNull(captor.getValue().getId()); // ID should be null before saving
        assertEquals("hashed", captor.getValue().getPassword()); // Password should be hashed


    }
}


