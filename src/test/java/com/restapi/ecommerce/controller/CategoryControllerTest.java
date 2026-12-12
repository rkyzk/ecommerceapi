package com.restapi.ecommerce.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import com.restapi.ecommerce.config.Profiles;
import com.restapi.ecommerce.config.TestSecurityConfig;
import com.restapi.ecommerce.entity.Product;
import com.restapi.ecommerce.payload.CategoryDTO;
import com.restapi.ecommerce.payload.CategoryResponse;
import com.restapi.ecommerce.security.jwt.JwtUtils;
import com.restapi.ecommerce.security.jwt.service.RefreshTokenServiceImpl;
import com.restapi.ecommerce.security.jwt.service.UserDetailsServiceImpl;
import com.restapi.ecommerce.service.CategoryService;

@WebMvcTest(CategoryController.class)
@ActiveProfiles(Profiles.NO_AUTH)
@ContextConfiguration(classes={TestSecurityConfig.class})
public class CategoryControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private CategoryService categoryService;

	@MockBean
	private JwtUtils jwtUtils;

	@MockBean
	private UserDetailsServiceImpl userDetailsServiceImpl;

	@MockBean
	RefreshTokenServiceImpl refreshTokenServiceImpl;

	/**
	 *  https://www.infoworld.com/article/2257877/unit-testing-spring-mvc-with-junit-5.html
	 * @throws Exception 
	 */
	@Test
	public void testGetCategoriesReturnRightValues() throws Exception {
		Set<Product> prodSet1 = new HashSet<>();
		
		//prodSet.add(new Product(1L, "testProd", 50, 1000, 0, 0, false, null, null, null, null));
		Product prod1 = new Product();
		Set<Product> prodSet2 = new HashSet<>();
		prodSet1.add(prod1);
		Product prod2 = new Product();
		prodSet2.add(prod2);
		List<CategoryDTO> categories = new ArrayList<CategoryDTO>();
		categories.add(new CategoryDTO(1L, "Category 1", prodSet1));
		categories.add(new CategoryDTO(2L, "Category 2", prodSet2));
		categories.add(new CategoryDTO(3L, "Category 3", prodSet2));
	    CategoryResponse resp = new CategoryResponse();
	    resp.setContent(categories);
	    resp.setPageNumber(0);
	    resp.setPageSize(8);
	    resp.setTotalElements(3L);
	    resp.setTotalPages(1);
	    resp.setLastPage(true);
	    when(categoryService.getCategories(anyInt(),anyInt(),anyString(),anyString())).thenReturn(resp);

	    mockMvc.perform(get("/api/public/categories"))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.length()").value(1))
	            .andExpect(jsonPath("$[0].content").value(categories))
	            .andExpect(jsonPath("$[0].pageNumber").value(0))
	            .andExpect(jsonPath("$[0].pageSize").value(8))
	            .andExpect(jsonPath("$[0].totalElements").value(3L))
	            .andExpect(jsonPath("$[0].totalPages").value(1))
	            .andExpect(jsonPath("$[0].lastPage").value(true));
	}
}
