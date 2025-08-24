package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.UserProfileCompletionRequestDto;
import com.genoyves.ces.dto.request.UserRegistrationRequestDto;
import com.genoyves.ces.dto.request.UserUpdateRequestDto;
import com.genoyves.ces.dto.response.UserResponseDto;
import com.genoyves.ces.entity.Location;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Level;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.mapper.LocationMapper;
import com.genoyves.ces.mapper.UserMapper;
import com.genoyves.ces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final LocationService locationService;
    private final LocationMapper locationMapper;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("No authenticated user found");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in database"));
    }

    public Page<UserResponseDto> searchLeaders(String name, Pageable pageable) {
        return userRepository.findByRoleInAndNameContainingIgnoreCase(
                List.of(Role.CELL_LEADER, Role.SECTOR_LEADER, Role.DISTRICT_LEADER),
                name,
                pageable
        ).map(userMapper::toResponseDto);
    }

    public UserDetails loadUserByUsername(String emailOrPhone) throws UsernameNotFoundException {
        // Support login by email or phone
        Optional<User> user = userRepository.findByEmail(emailOrPhone);
        if (user.isEmpty()) {
            user = userRepository.findByPhoneNumber(emailOrPhone);
        }

        return user.orElseThrow(() -> new UsernameNotFoundException("User not found: " + emailOrPhone));
    }

    public UserResponseDto createUser(User user) {
        User savedUser = userRepository.save(user);
        return userMapper.toResponseDto(savedUser);
    }

    public User createUser(UserRegistrationRequestDto request) {
        // Check if user already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }
        if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new RuntimeException("User with this phone number already exists");
        }

        // Create new user
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setMiddleName(request.getMiddleName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // Note: This should be encoded in production
        user.setLanguage(request.getLanguage());
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);
        return savedUser;
    }

    public UserResponseDto completeProfile(Long userId, UserProfileCompletionRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getProfileUrl() != null) {
            user.setProfileUrl(request.getProfileUrl());
        }
        if (request.getLevel() != null) {
            Level level = request.getLevel();
            if (level == Level.CELL) {
                user.setRole(Role.CELL_LEADER);
            } else if (level == Level.SECTOR) {
                user.setRole(Role.SECTOR_LEADER);
            } else if (level == Level.DISTRICT) {
                user.setRole(Role.DISTRICT_LEADER);
            }
        }
        if (request.getLocation() != null) {
            Location location = locationMapper.toEntity(request.getLocation());
            Location managedLocation = locationService.findOrCreateLocation(location);
            user.setLocation(managedLocation);
        }

        User savedUser = userRepository.save(user);
        return userMapper.toResponseDto(savedUser);
    }

    public UserResponseDto updateUser(Long userId, UserUpdateRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getMiddleName() != null) {
            user.setMiddleName(request.getMiddleName());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getProfileUrl() != null) {
            user.setProfileUrl(request.getProfileUrl());
        }
        if (request.getLocation() != null) {
            Location location = locationMapper.toEntity(request.getLocation());
            Location managedLocation = locationService.findOrCreateLocation(location);
            user.setLocation(managedLocation);
        }

        User savedUser = userRepository.save(user);
        return userMapper.toResponseDto(savedUser);
    }

    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public Optional<UserResponseDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponseDto);
    }

    public Optional<UserResponseDto> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponseDto);
    }

    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}