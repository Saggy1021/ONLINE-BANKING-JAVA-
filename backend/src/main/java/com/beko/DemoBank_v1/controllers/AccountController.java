package com.beko.DemoBank_v1.controllers;

import com.beko.DemoBank_v1.helpers.GenAccountNumber;
import com.beko.DemoBank_v1.models.User;
import com.beko.DemoBank_v1.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpSession;
import java.util.Map;

@Controller
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;

    @PostMapping("/create_account")
    public ResponseEntity<?> createAccount(@RequestBody Map<String, String> requestMap, HttpSession session) {
        String accountName = requestMap != null ? requestMap.get("account_name") : null;
        String accountType = requestMap != null ? requestMap.get("account_type") : null;

        if (accountName == null || accountName.trim().isEmpty() || accountType == null || accountType.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Account name and account type cannot be empty!");
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You must login first.");
        }

        int setAccountNumber = GenAccountNumber.generateAccountNumber();
        String bankAccountNumber = Integer.toString(setAccountNumber);
        int userId = Integer.parseInt(user.getUser_id());

        accountRepository.createBankAccount(userId, bankAccountNumber, accountName.trim(), accountType.trim());

        return ResponseEntity.ok(accountRepository.getUserAccountsById(userId));
    }
}
