package com.beko.DemoBank_v1;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER,VALUE;DB_CLOSE_DELAY=-1",
		"app.mail.enabled=false",
		"app.mail.auto-verify=true"
})
class DemoBankV1ApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void contextLoads() {
	}

	@Test
	void unauthorizedDashboardReturns401() throws Exception {
		mockMvc.perform(get("/app/dashboard"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void fullBankingWorkflowSucceeds() throws Exception {
		String email = "alice.tester@example.com";
		String password = "Password123!";

		// 1. Register user
		String registerBody = "{"
				+ "\"first_name\":\"Alice\","
				+ "\"last_name\":\"Tester\","
				+ "\"email\":\"" + email + "\","
				+ "\"password\":\"" + password + "\""
				+ "}";
		mockMvc.perform(post("/register")
						.param("confirm_password", password)
						.contentType(MediaType.APPLICATION_JSON)
						.content(registerBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email));

		// 2. Login and extract JWT
		String loginBody = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
		MvcResult loginResult = mockMvc.perform(post("/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.access_token").isNotEmpty())
				.andReturn();

		String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
				.get("access_token").asText();
		String authHeader = "Bearer " + token;

		// 3. Create two accounts
		mockMvc.perform(post("/account/create_account")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"account_name\":\"Main Checking\",\"account_type\":\"Checking\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		MvcResult accResult = mockMvc.perform(post("/account/create_account")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"account_name\":\"Emergency Savings\",\"account_type\":\"Savings\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andReturn();

		JsonNode accounts = objectMapper.readTree(accResult.getResponse().getContentAsString());
		int checkingId = accounts.get(0).get("account_id").asInt();
		int savingsId = accounts.get(1).get("account_id").asInt();

		// 4. Deposit $500 into checking
		mockMvc.perform(post("/transact/deposit")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"account_id\":\"" + checkingId + "\",\"deposit_amount\":\"500\"}"))
				.andExpect(status().isOk());

		// 5. Transfer $150 from checking to savings
		mockMvc.perform(post("/transact/transfer")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"sourceAccount\":\"" + checkingId + "\",\"targetAccount\":\"" + savingsId + "\",\"amount\":\"150\"}"))
				.andExpect(status().isOk());

		// 6. Withdraw $50 from checking
		mockMvc.perform(post("/transact/withdraw")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"account_id\":\"" + checkingId + "\",\"withdrawal_amount\":\"50\"}"))
				.andExpect(status().isOk());

		// 7. Make payment of $25 from checking
		mockMvc.perform(post("/transact/payment")
						.header("Authorization", authHeader)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"account_id\":\"" + checkingId + "\",\"beneficiary\":\"Electric Co\",\"account_number\":\"99887766\",\"reference\":\"INV-101\",\"payment_amount\":\"25\"}"))
				.andExpect(status().isOk());

		// 8. Verify dashboard total balance = 500 - 50 - 25 = 425.00
		mockMvc.perform(get("/app/dashboard")
						.header("Authorization", authHeader))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalBalance").value(425.0));

		// 9. Verify transaction history view
		mockMvc.perform(get("/app/transaction_history")
						.header("Authorization", authHeader))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.transaction_history", hasSize(4)));

		// 10. Verify payment history view
		mockMvc.perform(get("/app/payment_history")
						.header("Authorization", authHeader))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.payment_history", hasSize(1)));
	}
}
