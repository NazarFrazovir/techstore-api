package com.techstore.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.techstore.dto.ProductResponse;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

	@Test
	void getProductsReturnsSeededCatalog() throws Exception {
		mockMvc.perform(get("/api/v1/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(3))))
				.andExpect(jsonPath("$.content[0].name").exists());
	}

	@Test
	void getProductsFiltersByCategory() throws Exception {
		mockMvc.perform(get("/api/v1/products").param("category", "laptops"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(2)))
				.andExpect(jsonPath("$.content[0].categorySlug").value("laptops"));
	}

	@Test
	void getProductReturnsSingleItem() throws Exception {
		mockMvc.perform(get("/api/v1/products/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("MacBook Pro 14\""))
				.andExpect(jsonPath("$.brand").value("Apple"));
	}

	@Test
	void getProductWhenMissingReturns404() throws Exception {
		mockMvc.perform(get("/api/v1/products/9999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Product not found with id: 9999"));
	}

	@Test
	void createUpdateAndDeleteProduct() throws Exception {
		String createPayload = """
				{
				  "name": "iPad Air",
				  "brand": "Apple",
				  "categoryId": 1,
				  "price": 599.99,
				  "stockQuantity": 12,
				  "specifications": "{\\"storage\\":\\"128GB\\"}"
				}
				""";

		MvcResult createResult = mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("iPad Air"))
				.andReturn();

		ProductResponse created = objectMapper.readValue(
				createResult.getResponse().getContentAsString(),
				ProductResponse.class);
		long productId = created.id();

		String updatePayload = """
				{
				  "name": "iPad Air M2",
				  "brand": "Apple",
				  "categoryId": 1,
				  "price": 649.99,
				  "stockQuantity": 10,
				  "specifications": "{\\"storage\\":\\"256GB\\"}"
				}
				""";

		mockMvc.perform(put("/api/v1/products/{id}", productId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(updatePayload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("iPad Air M2"))
				.andExpect(jsonPath("$.price").value(649.99));

		mockMvc.perform(delete("/api/v1/products/{id}", productId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/products/{id}", productId))
				.andExpect(status().isNotFound());
	}

}