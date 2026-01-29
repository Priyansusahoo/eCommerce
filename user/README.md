```user-service/
├── src/main/java/com/example/userservice/
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── KafkaConfig.java
│   │   ├── VirtualThreadConfig.java
│   │   └── GrpcConfig.java
│   ├── controller/
│   │   ├── UserController.java
│   │   └── AddressController.java
│   ├── service/
│   │   ├── UserService.java
│   │   ├── AuthService.java
│   │   ├── JwtService.java
│   │   └── AddressService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── AddressRepository.java
│   ├── model/
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   └── Address.java
│   │   ├── dto/
│   │   │   ├── UserDTO.java
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   └── AddressDTO.java
│   │   └── enums/
│   │       └── Role.java
│   ├── security/
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityUtils.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── UserAlreadyExistsException.java
│   ├── logging/
│   │   └── KafkaLogProducer.java
│   └── UserServiceApplication.java
└── src/main/resources/
└── application.yml
```