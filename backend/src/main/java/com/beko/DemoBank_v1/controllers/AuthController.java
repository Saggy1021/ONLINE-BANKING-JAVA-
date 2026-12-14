package com.beko.DemoBank_v1.controllers;

import com.beko.DemoBank_v1.helpers.authorization.JwtService;
import com.beko.DemoBank_v1.models.User;
import com.beko.DemoBank_v1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Autowired
    public AuthController(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> requestMap,
                                   HttpSession session, HttpServletResponse response) {

        String email = requestMap != null ? requestMap.get("email") : null;
        String password = requestMap != null ? requestMap.get("password") : null;

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body("Username or Password Cannot Be Empty.");
        }

        String getEmailInDatabase = userRepository.getUserEmail(email.trim());
        if (getEmailInDatabase == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect Username or Password");
        }

        String getPasswordInDatabase = userRepository.getUserPassword(getEmailInDatabase);
        if (getPasswordInDatabase == null || !BCrypt.checkpw(password, getPasswordInDatabase)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect Username or Password");
        }

        int verified = userRepository.isVerified(getEmailInDatabase);
        if (verified != 1) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account verification required.");
        }

        User user = userRepository.getUserDetails(getEmailInDatabase);
        String jwt = jwtService.generateToken(user.getEmail());

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "Authentication confirmed");
        responseBody.put("access_token", jwt);

        session.setAttribute("user", user);
        session.setAttribute("token", jwt);
        session.setAttribute("authenticated", true);

        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Logged out successfully.");
    }
}
