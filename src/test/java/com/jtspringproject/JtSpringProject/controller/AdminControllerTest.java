package com.jtspringproject.JtSpringProject.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.jtspringproject.JtSpringProject.models.Category;
import com.jtspringproject.JtSpringProject.models.Product;
import com.jtspringproject.JtSpringProject.models.User;
import com.jtspringproject.JtSpringProject.services.categoryService;
import com.jtspringproject.JtSpringProject.services.productService;
import com.jtspringproject.JtSpringProject.services.userService;


class AdminControllerTest {
        @Test
        public void testIndex() throws Exception {
            // Given
            String username = "testUser";
            when(userService.getUserByUsername(username)).thenReturn(new User());

            // When
            mockMvc.perform(get("/admin/index"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("username", username));

            // Then
            verify(userService, times(1)).getUserByUsername(username);
        }

        @Test
        public void testIndexNoUser() throws Exception {
            // Given
            when(userService.getUserByUsername("testUser")).thenReturn(null);

            // When
            mockMvc.perform(get("/admin/index"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("msg"));

            // Then
            verify(userService, times(1)).getUserByUsername("testUser");
        }

        @Test
        public void testAdminLogin() throws Exception {
            // Given
            when(userService.getUserByUsername("testUser")).thenReturn(new User());

            // When
            mockMvc.perform(get("/admin/login"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("adminlogin"));

            // Then
            verify(userService, times(1)).getUserByUsername("testUser");
        }

        @Test
        public void testAdminLoginError() throws Exception {
            // Given
            when(userService.getUserByUsername("testUser")).thenReturn(new User());
            when(userService.updateUserProfile(1, "testUser", "testEmail", "testPassword", "testAddress"))
                    .thenReturn(new User());

            // When
            mockMvc.perform(get("/admin/login?error=true"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("msg", "Invalid username or password. Please try again."));

            // Then
            verify(userService, times(1)).getUserByUsername("testUser");
        }

        @Test
        public void testAdminHome() throws Exception {
            // Given
            Authentication authentication = new UsernamePasswordAuthenticationToken("testUser", "testPassword", null);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // When
            mockMvc.perform(get("/admin/Dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("admin", "testUser"));

            // Then
            verify(SecurityContextHolder, times(1)).getContext();
        }

        @Test
        public void testGetCategories() throws Exception {
            // Given
            List<Category> categories = new ArrayList<>();
            when(categoryService.getCategories()).thenReturn(categories);

            // When
            mockMvc.perform(get("/admin/categories"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute(VIEW_CATEGORIES, categories));

            // Then
            verify(categoryService, times(1)).getCategories();
        }

        @Test
        public void testAddCategory() throws Exception {
            // Given
            when(categoryService.addCategory("testCategory")).thenReturn(true);

            // When
            mockMvc.perform(post("/admin/categories").param("categoryname", "testCategory"))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrl("/admin/categories"));

            // Then
            verify(categoryService, times(1)).addCategory("testCategory");
        }

        @Test
        public void testDeleteCategory() throws Exception {
            // Given
            when(categoryService.deleteCategory(1)).thenReturn(true);

            // When
            mockMvc.perform(post("/admin/categories/delete").param("id", "1"))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrl("/admin/categories"));

            // Then
            verify(categoryService, times(1)).deleteCategory(1);
        }

        @Test
        public void testUpdateCategory() throws Exception {
            // Given
            when(categoryService.updateCategory(1, "testCategory")).thenReturn(true);

            // When
            mockMvc.perform(post("/admin/categories/update").param("categoryid", "1").param("categoryname", "testCategory"))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrl("/admin/categories"));

            // Then
            verify(categoryService, times(1)).updateCategory(1, "testCategory");
        }

        @Test
        public void testGetProducts() throws Exception {
            // Given
            List<Product> products = new ArrayList<>();
            when(productService.getProducts()).thenReturn(products);

            // When
            mockMvc.perform(get("/admin/products"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("products", products));

            // Then
            verify(productService, times(1)).getProducts();
        }

        @Test
        public void testGetProductsEmpty() throws Exception {
            // Given
            List<Product> products = new ArrayList<>();
            when(productService.getProducts()).thenReturn(products);

            // When
            mockMvc.perform(get("/admin/products"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("msg"));

            // Then
            verify(productService, times(1)).getProducts();
        }

        @Test
        public void testAddProduct() throws Exception {
            // Given
            Product product = new Product();
            when(productService.addProduct(product)).thenReturn(true);

            // When
            mockMvc.perform(post("/admin/products/add").param("name", "testProduct").param("categoryid", "1")
                    .param("price", "10").param("weight", "1").param("quantity", "1").param("description", "testDescription")
                    .param("productImage", "testImage"))
                    .andExpect(status().isFound())
                    .andExpect(redirectedUrl("/admin/products"));

            // Then
            verify(productService, times(1)).addProduct(product);
        }

}
