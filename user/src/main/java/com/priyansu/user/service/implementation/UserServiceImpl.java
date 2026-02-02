package com.priyansu.user.service.implementation;

import com.priyansu.user.common.helper.JwtHelper;
import com.priyansu.user.exception.UserAlreadyExistsException;
import com.priyansu.user.exception.UserCredentialsInvalidException;
import com.priyansu.user.exception.UserNotFoundException;
import com.priyansu.user.logging.KafkaLogProducer;
import com.priyansu.user.model.dto.AddressResponse;
import com.priyansu.user.model.dto.LoginRequest;
import com.priyansu.user.model.dto.RegisterRequest;
import com.priyansu.user.model.dto.UserResponse;
import com.priyansu.user.model.entity.Address;
import com.priyansu.user.model.entity.User;
import com.priyansu.user.model.entity.embedded.Role;
import com.priyansu.user.repository.UserRepository;
import com.priyansu.user.service.UserService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;
    private final KafkaLogProducer logProducer;


    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtHelper jwtHelper, KafkaLogProducer logProducer) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtHelper = jwtHelper;
        this.logProducer = logProducer;
    }


    @Transactional
    @Override
    public UserResponse register(RegisterRequest request) {
        log.info("Registering user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail()))
            throw new UserAlreadyExistsException("User already exists");

        log.debug("New user registration: {}", request.getEmail());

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

        return mapToUserResponse(savedUser);
    }


    @Async("virtualThreadExecutor")
    @Override
    public String login(LoginRequest request) {
        log.info("Processing login for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                                  .orElseThrow(() -> new UserNotFoundException("User not found with email: ".concat(request.getEmail())));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new UserCredentialsInvalidException("Invalid credentials for email: ".concat(request.getEmail()));


        String token = jwtHelper.getJwtToken(user);

        Map<String, Object> logData = Map.of(
            "event", "USER_LOGIN",
            "userId", user.getId(),
            "timestamp", Instant.now(),
            "thread", Thread.currentThread().toString()
        );

        logProducer.sendLog("user-events", logData);

        return token;
    }


    @Override
    public UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(UUID.fromString(userId))
                                  .orElseThrow(() -> new UserNotFoundException("User not found with id ".concat(userId.toString())));
        return mapToUserResponse(user);
    }


    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId().toString());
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
