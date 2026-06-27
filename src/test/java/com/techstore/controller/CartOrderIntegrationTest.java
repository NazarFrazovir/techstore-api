package com.techstore.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CartOrderIntegrationTest {

	private static final long USER_ID = 42L;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void fullCheckoutFlowReducesStockAndClearsCart() throws Exception {
		mockMvc.perform(get("/api/v1/products/5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stockQuantity").value(50));

		mockMvc.perform(post("/api/v1/carts/{userId}/items", USER_ID)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"productId":5,"quantity":2}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.totalAmount").value(499.98));

		mockMvc.perform(post("/api/v1/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":42}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.totalAmount").value(499.98))
				.andExpect(jsonPath("$.items", hasSize(1)));

		mockMvc.perform(get("/api/v1/carts/{userId}", USER_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(0)));

		mockMvc.perform(get("/api/v1/products/5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stockQuantity").value(48));
	}

	@Test
	void checkoutEmptyCartReturnsConflict() throws Exception {
		mockMvc.perform(post("/api/v1/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":999}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Cannot checkout an empty cart"));
	}

	@Test
	void insufficientStockOnAddReturnsConflict() throws Exception {
		mockMvc.perform(post("/api/v1/carts/{userId}/items", 77)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"productId":5,"quantity":1000}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").exists());
	}

	@Test
	void cancelOrderRestoresStock() throws Exception {
		mockMvc.perform(post("/api/v1/carts/{userId}/items", 88)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"productId":6,"quantity":1}
								"""))
				.andExpect(status().isCreated());

		String orderResponse = mockMvc.perform(post("/api/v1/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":88}
								"""))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		long orderId = new com.fasterxml.jackson.databind.ObjectMapper()
				.readTree(orderResponse)
				.get("id")
				.asLong();

		mockMvc.perform(get("/api/v1/products/6"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stockQuantity").value(19));

		mockMvc.perform(patch("/api/v1/orders/{id}/status", orderId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"CANCELLED"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));

		mockMvc.perform(get("/api/v1/products/6"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stockQuantity").value(20));
	}

	@Test
	void invalidStatusTransitionReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/v1/carts/{userId}/items", 55)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"productId":7,"quantity":1}
								"""))
				.andExpect(status().isCreated());

		String orderResponse = mockMvc.perform(post("/api/v1/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"userId":55}
								"""))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		long orderId = new com.fasterxml.jackson.databind.ObjectMapper()
				.readTree(orderResponse)
				.get("id")
				.asLong();

		mockMvc.perform(patch("/api/v1/orders/{id}/status", orderId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"DELIVERED"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void removeItemFromCart() throws Exception {
		mockMvc.perform(post("/api/v1/carts/{userId}/items", 33)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"productId":1,"quantity":1}
								"""))
				.andExpect(status().isCreated());

		mockMvc.perform(delete("/api/v1/carts/{userId}/items/{productId}", 33, 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(0)));
	}

}