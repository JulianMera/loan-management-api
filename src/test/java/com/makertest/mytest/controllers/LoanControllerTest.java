package com.makertest.mytest.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.makertest.mytest.dto.LoanRequestDTO;
import com.makertest.mytest.dto.LoanResponseDTO;
import com.makertest.mytest.models.enums.LoanStatus;
import com.makertest.mytest.security.JwtAuthFilter;
import com.makertest.mytest.services.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LoanService loanService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Test
    @WithMockUser(username = "user@test.com", roles = "USER")
    void requestLoan_shouldReturnCreated() throws Exception {
        LoanRequestDTO request = new LoanRequestDTO(new BigDecimal("1000.00"), 6);
        LoanResponseDTO response = new LoanResponseDTO(
                1L, new BigDecimal("1000.00"), 6, LoanStatus.PENDING, "user@test.com");

        when(loanService.requestLoan(any(LoanRequestDTO.class), eq("user@test.com"))).thenReturn(response);

        mockMvc.perform(post("/api/loans/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.amount").value(1000.00));
    }

    @Test
    @WithMockUser(username = "admin@bank.com", roles = "ADMIN")
    void approveLoan_shouldReturnApprovedLoan() throws Exception {
        LoanResponseDTO response = new LoanResponseDTO(
                1L, new BigDecimal("1000.00"), 6, LoanStatus.APPROVED, "user@test.com");

        when(loanService.approveLoan(1L)).thenReturn(response);

        mockMvc.perform(post("/api/loans/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @WithMockUser(username = "user@test.com", roles = "USER")
    void getMyLoans_shouldReturnUserLoans() throws Exception {
        LoanResponseDTO response = new LoanResponseDTO(
                1L, new BigDecimal("1000.00"), 6, LoanStatus.PENDING, "user@test.com");

        when(loanService.getLoansByUser("user@test.com")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/loans/my-loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userEmail").value("user@test.com"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }
}
