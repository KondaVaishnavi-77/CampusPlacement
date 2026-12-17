package com.example.CampusPlacement.service;

import com.example.CampusPlacement.dto.AuthResponse;
import com.example.CampusPlacement.dto.LoginRequest;
import com.example.CampusPlacement.dto.RegisterRequest;
import com.example.CampusPlacement.entity.*;
import com.example.CampusPlacement.exception.ConflictException;
import com.example.CampusPlacement.exception.ResourceNotFoundException;
import com.example.CampusPlacement.repository.AdminRepository;
import com.example.CampusPlacement.repository.StudentRepository;
import com.example.CampusPlacement.repository.UserRepository;
import com.example.CampusPlacement.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       AdminRepository adminRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse registerStudent(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String rollNumber = request.getRollNumber().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(email) || studentRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(rollNumber)) {
            throw new ConflictException("A student with roll number " + rollNumber + " is already registered.");
        }

        User user = new User(email, passwordEncoder.encode(request.getPassword()), Role.STUDENT);
        user = userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setName(request.getName().trim());
        student.setRollNumber(rollNumber);
        student.setEmail(email);
        student.setPhone(request.getPhone().trim());
        student.setBranch(request.getBranch().trim().toUpperCase());
        student.setCgpa(request.getCgpa());
        student.setBacklogs(request.getBacklogs());
        student.setGraduationYear(request.getGraduationYear());
        student.setSkills(request.getSkills() != null ? request.getSkills().trim() : "");
        student = studentRepository.save(student);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getId(),
                student.getId(),
                null,
                student.getName(),
                user.getEmail(),
                "Registration successful"
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account is disabled.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return buildAuthResponse(user, token, "Login successful");
    }

    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildAuthResponse(user, null, "Authenticated user");
    }

    private AuthResponse buildAuthResponse(User user, String token, String message) {
        Long studentId = null;
        Long adminId = null;
        String displayName = user.getEmail();

        if (user.getRole() == Role.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId()).orElse(null);
            if (student != null) {
                studentId = student.getId();
                displayName = student.getName();
            }
        } else if (user.getRole() == Role.ADMIN) {
            Admin admin = adminRepository.findByUserId(user.getId()).orElse(null);
            if (admin != null) {
                adminId = admin.getId();
                displayName = admin.getFullName();
            }
        }

        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getId(),
                studentId,
                adminId,
                displayName,
                user.getEmail(),
                message
        );
    }
}
