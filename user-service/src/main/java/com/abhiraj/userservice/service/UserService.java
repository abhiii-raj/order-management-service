package com.abhiraj.userservice.service;

import com.abhiraj.userservice.dto.UserRequestDto;
import com.abhiraj.userservice.dto.UserResponseDto;
import com.abhiraj.userservice.entity.User;
import com.abhiraj.userservice.exception.DuplicateEmailException;
import com.abhiraj.userservice.exception.UserNotFoundException;
import com.abhiraj.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request){
        String email = normalizeEmail(request.getEmail());
        if(userRepository.existsByEmail(email)){
            throw new DuplicateEmailException("User already exists with email " + email);
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone());

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    public UserResponseDto getUserById(Long id){
        User user = userRepository.findById(id)
                                  .orElseThrow(()->
                new UserNotFoundException("User not found with id "+ id));

        return mapToResponse(user);
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto requestDto){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with id "+ id));

        String email = normalizeEmail(requestDto.getEmail());
        if(userRepository.existsByEmailandIdNot(email, id)){
            throw new DuplicateEmailException("Email already used by another user: "+email);
        }
        user.setName(requestDto.getName().trim());
        user.setName(email);
        user.setPhone(requestDto.getEmail());

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found with id: "+id));
        userRepository.deleteById(id);
    }
    public List<UserResponseDto> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private String normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponseDto mapToResponse(User user){
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );
    }
}
