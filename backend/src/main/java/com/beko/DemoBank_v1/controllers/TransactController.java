package com.beko.DemoBank_v1.controllers;

import com.beko.DemoBank_v1.models.PaymentRequest;
import com.beko.DemoBank_v1.models.TransferRequest;
import com.beko.DemoBank_v1.models.User;
import com.beko.DemoBank_v1.repository.AccountRepository;
import com.beko.DemoBank_v1.repository.PaymentRepository;
import com.beko.DemoBank_v1.repository.TransactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/transact")
public class TransactController {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TransactRepository transactRepository;

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, String> requestMap, HttpSession session) {
        String depositAmount = requestMap != null ? requestMap.get("deposit_amount") : null;
        String accountID = requestMap != null ? requestMap.get("account_id") : null;

        if (depositAmount == null || depositAmount.trim().isEmpty() || accountID == null || accountID.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Deposit amount and account ID cannot be empty.");
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You must login first.");
        }

        int accId = Integer.parseInt(accountID);
        int userId = Integer.parseInt(user.getUser_id());
        double depositAmountValue = Double.parseDouble(depositAmount);

        if (depositAmountValue <= 0) {
            return ResponseEntity.badRequest().body("Deposit amount must be greater than zero.");
        }

        Double currentBalance = accountRepository.getAccountBalance(userId, accId);
        if (currentBalance == null) {
            return ResponseEntity.badRequest().body("Account not found.");
        }

        double newBalance = currentBalance + depositAmountValue;
        accountRepository.changeAccountsBalanceById(newBalance, accId);
        transactRepository.logTransaction(accId, "deposit", depositAmountValue, "online", "success", "Deposit Transaction Successful", LocalDateTime.now());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Amount Deposited Successfully.");
        response.put("accounts", accountRepository.getUserAccountsById(userId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request, HttpSession session) {
        String transferFrom = request.getSourceAccount();
        String transferTo = request.getTargetAccount();
        String transferAmountStr = request.getAmount();

        if (transferFrom == null || transferFrom.trim().isEmpty()
                || transferTo == null || transferTo.trim().isEmpty()
                || transferAmountStr == null || transferAmountStr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("The account transferring from and to along with the amount cannot be empty!");
        }

        int transferFromId = Integer.parseInt(transferFrom);
        int transferToId = Integer.parseInt(transferTo);
        double transferAmount = Double.parseDouble(transferAmountStr);

        if (transferFromId == transferToId) {
            return ResponseEntity.badRequest().body("Cannot Transfer Into The Same Account, Please select the appropriate account to perform transfer.");
        }

        if (transferAmount <= 0) {
            return ResponseEntity.badRequest().body("Cannot Transfer an amount of 0 (Zero) or negative value.");
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You must login first.");
        }

        int userId = Integer.parseInt(user.getUser_id());
        Double currentBalanceFrom = accountRepository.getAccountBalance(userId, transferFromId);
        Double currentBalanceTo = accountRepository.getAccountBalance(userId, transferToId);

        if (currentBalanceFrom == null || currentBalanceTo == null) {
            return ResponseEntity.badRequest().body("Source or target account not found.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (currentBalanceFrom < transferAmount) {
            transactRepository.logTransaction(transferFromId, "transfer", transferAmount, "online", "failed", "Insufficient funds.", now);
            return ResponseEntity.badRequest().body("You have insufficient Funds to perform this transfer.");
        }

        accountRepository.changeAccountsBalanceById(currentBalanceFrom - transferAmount, transferFromId);
        accountRepository.changeAccountsBalanceById(currentBalanceTo + transferAmount, transferToId);
        transactRepository.logTransaction(transferFromId, "Transfer", transferAmount, "online", "success", "Transfer Transaction Successful", now);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Transfer completed successfully.");
        response.put("accounts", accountRepository.getUserAccountsById(userId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, String> requestMap, HttpSession session) {
        String withdrawalAmountStr = requestMap != null ? requestMap.get("withdrawal_amount") : null;
        String accountIdStr = requestMap != null ? requestMap.get("account_id") : null;

        if (withdrawalAmountStr == null || withdrawalAmountStr.trim().isEmpty() || accountIdStr == null || accountIdStr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Account withdrawing from and withdrawal amount cannot be empty!");
        }

        int accountId = Integer.parseInt(accountIdStr);
        double withdrawalAmount = Double.parseDouble(withdrawalAmountStr);

        if (withdrawalAmount <= 0) {
            return ResponseEntity.badRequest().body("Withdrawal amount must be greater than 0.");
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You must login first.");
        }

        int userId = Integer.parseInt(user.getUser_id());
        Double currentBalance = accountRepository.getAccountBalance(userId, accountId);
        if (currentBalance == null) {
            return ResponseEntity.badRequest().body("Account not found.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (currentBalance < withdrawalAmount) {
            transactRepository.logTransaction(accountId, "withdrawal", withdrawalAmount, "online", "failed", "Insufficient funds.", now);
            return ResponseEntity.badRequest().body("You have insufficient Funds to perform this withdrawal.");
        }

        accountRepository.changeAccountsBalanceById(currentBalance - withdrawalAmount, accountId);
        transactRepository.logTransaction(accountId, "Withdrawal", withdrawalAmount, "online", "success", "Withdrawal Transaction Successful", now);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal Successful!");
        response.put("accounts", accountRepository.getUserAccountsById(userId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/payment")
    public ResponseEntity<?> payment(@RequestBody PaymentRequest request, HttpSession session) {
        String beneficiary = request.getBeneficiary();
        String accountNumber = request.getAccount_number();
        String accountIdStr = request.getAccount_id();
        String reference = request.getReference();
        String paymentAmountStr = request.getPayment_amount();

        if (beneficiary == null || beneficiary.trim().isEmpty()
                || accountNumber == null || accountNumber.trim().isEmpty()
                || accountIdStr == null || accountIdStr.trim().isEmpty()
                || paymentAmountStr == null || paymentAmountStr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Beneficiary, account number, account paying from and account payment amount cannot be empty.");
        }

        int accountID = Integer.parseInt(accountIdStr);
        double paymentAmount = Double.parseDouble(paymentAmountStr);

        if (paymentAmount <= 0) {
            return ResponseEntity.badRequest().body("Payment amount must be greater than 0.");
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("You must login first.");
        }

        int userId = Integer.parseInt(user.getUser_id());
        Double currentBalance = accountRepository.getAccountBalance(userId, accountID);
        if (currentBalance == null) {
            return ResponseEntity.badRequest().body("Account not found.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (currentBalance < paymentAmount) {
            String reasonCode = "Could not process payment due to insufficient funds.";
            paymentRepository.makePayment(accountID, beneficiary, accountNumber, paymentAmount, reference, "failed", reasonCode, now);
            transactRepository.logTransaction(accountID, "Payment", paymentAmount, "online", "failed", "Insufficient funds.", now);
            return ResponseEntity.badRequest().body("You have insufficient Funds to perform this payment.");
        }

        accountRepository.changeAccountsBalanceById(currentBalance - paymentAmount, accountID);
        String reasonCode = "Payment Processed Successfully!";
        paymentRepository.makePayment(accountID, beneficiary, accountNumber, paymentAmount, reference, "success", reasonCode, now);
        transactRepository.logTransaction(accountID, "Payment", paymentAmount, "online", "success", "Payment Transaction Successful", now);

        Map<String, Object> response = new HashMap<>();
        response.put("message", reasonCode);
        response.put("accounts", accountRepository.getUserAccountsById(userId));
        return ResponseEntity.ok(response);
    }
}
