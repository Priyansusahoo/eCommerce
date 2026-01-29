package com.priyansu.user.service.implementation;

import com.priyansu.user.exception.UserAlreadyExistsException;
import com.priyansu.user.logging.KafkaLogProducer;
import com.priyansu.user.model.dto.AddressResponse;
import com.priyansu.user.model.dto.LoginRequest;
import com.priyansu.user.model.dto.RegisterRequest;
import com.priyansu.user.model.dto.UserResponse;
import com.priyansu.user.model.entity.Address;
import com.priyansu.user.model.entity.User;
import com.priyansu.user.model.enums.Role;
import com.priyansu.user.repository.UserRepository;
import com.priyansu.user.security.JwtUtil;
import com.priyansu.user.service.UserService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final KafkaLogProducer logProducer;



    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, KafkaLogProducer logProducer) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.logProducer = logProducer;
    }



    @Async("virtualThreadExecutor")
    @Transactional
    @Override
    public CompletableFuture<UserResponse> register(RegisterRequest request) {
            log.info("Registering user with email: {} on virtual thread: {}",
                    request.getEmail(), Thread.currentThread());

            userRepository.findByEmail(request.getEmail())
                    .ifPresent(user -> {
                        throw new UserAlreadyExistsException("User already exists");
                    });
            User user = User.builder()
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .roles(Set.of(Role.ROLE_USER))
                    .enabled(true)
                    .build();

            User savedUser = userRepository.save(user);

            Map<String, Object> logData = Map.of(
                    "event", "USER_REGISTERED",
                    "userId", savedUser.getId(),
                    "timestamp", Instant.now().toString(),
                    "thread", Thread.currentThread().toString()
            );
            logProducer.sendLog("user-events", logData);
            return CompletableFuture.completedFuture(mapToUserResponse(savedUser));
    }



    @Async("virtualThreadExecutor")
    @Override
    public CompletableFuture<String> login(LoginRequest request) {
            log.info("Processing login for email: {} on virtual thread: {}",
                    request.getEmail(), Thread.currentThread());

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid credentials");
            }
            String token = jwtUtil.generateToken(user);
            Map<String, Object> logData = Map.of(
                    "event", "USER_LOGIN",
                    "userId", user.getId(),
                    "timestamp", Instant.now(),
                    "thread", Thread.currentThread().toString()
            );
            logProducer.sendLog("user-events", logData);
            return CompletableFuture.completedFuture(token);
    }



    @Override
    public UserResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToUserResponse(user);
    }



    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEnabled(user.isEnabled());
        response.setRoles(user.getRoles());

        List<AddressResponse> addressResponses = user.getAddresses().stream()
                .map(this::mapToAddressResponse)
                .collect(Collectors.toList());
        response.setAddresses(addressResponses);

        return response;
    }



    private AddressResponse mapToAddressResponse(Address address) {
        AddressResponse response = new AddressResponse();
        response.setId(address.getId());
        response.setStreet(address.getStreet());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setZipCode(address.getZipCode());
        return response;
    }
}
