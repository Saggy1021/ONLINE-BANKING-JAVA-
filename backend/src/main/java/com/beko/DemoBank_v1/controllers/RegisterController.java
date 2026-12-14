package com.beko.DemoBank_v1.controllers;

import com.beko.DemoBank_v1.helpers.HTML;
import com.beko.DemoBank_v1.helpers.Token;
import com.beko.DemoBank_v1.mailMessenger.MailMessenger;
import com.beko.DemoBank_v1.models.User;
import com.beko.DemoBank_v1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.mail.MessagingException;
import javax.validation.Valid;
import java.util.*;

@RestController
public class RegisterController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MailMessenger mailMessenger;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.auto-verify:true}")
    private boolean autoVerify;

    @Value("${app.mail.from:noreply@demobank.local}")
    private String mailFrom;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody User user,
            BindingResult bindingResult,
            @RequestParam(value = "confirm_password", required = false, defaultValue = "") String confirmPassword) {

        if (bindingResult.hasErrors()) {
            List<String> errorMessages = new ArrayList<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.add(error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errorMessages);
        }

        if (confirmPassword == null || confirmPassword.isEmpty()) {
            return ResponseEntity.badRequest().body("Confirm password field cannot be empty.");
        }

        String firstName = user.getFirst_name();
        String lastName = user.getLast_name();
        String email = user.getEmail();
        String password = user.getPassword();

        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body("Passwords do not match.");
        }

        if (userRepository.getUserEmail(email) != null) {
            return ResponseEntity.badRequest().body("An account with this email already exists.");
        }

        String token = Token.generateToken();
        Random rand = new Random();
        int bound = 123;
        int code = bound * rand.nextInt(bound);
        String codeStr = Integer.toString(code);

        String emailBody = HTML.htmlEmailTemplate(token, codeStr);
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        userRepository.registerUser(firstName, lastName, email, hashedPassword, token, codeStr);

        if (mailEnabled) {
            try {
                mailMessenger.sendHtmlEmail(mailFrom, email, "Verify Account", emailBody);
            } catch (MessagingException e) {
                return ResponseEntity.internalServerError().body("Failed to send verification email: " + e.getMessage());
            }
        } else if (autoVerify) {
            userRepository.verifyAccount(token, codeStr);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", mailEnabled
                ? "Registration success. Please check your email and verify your account."
                : "Registration success. Account verified for local development.");
        response.put("email", email);
        return ResponseEntity.ok(response);
    }
}
