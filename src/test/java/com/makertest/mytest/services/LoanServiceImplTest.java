package com.makertest.mytest.services;

import com.makertest.mytest.dto.LoanRequestDTO;
import com.makertest.mytest.dto.LoanResponseDTO;
import com.makertest.mytest.exceptions.InvalidLoanStateException;
import com.makertest.mytest.exceptions.ResourceNotFoundException;
import com.makertest.mytest.models.Loan;
import com.makertest.mytest.models.User;
import com.makertest.mytest.models.enums.LoanStatus;
import com.makertest.mytest.models.enums.Role;
import com.makertest.mytest.repositories.LoanRepository;
import com.makertest.mytest.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private User user;
    private Loan pendingLoan;
    private LoanRequestDTO loanRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("user@test.com")
                .password("encoded")
                .role(Role.USER)
                .build();

        pendingLoan = Loan.builder()
                .id(10L)
                .amount(new BigDecimal("5000.00"))
                .termMonths(12)
                .status(LoanStatus.PENDING)
                .user(user)
                .build();

        loanRequest = new LoanRequestDTO(new BigDecimal("5000.00"), 12);
    }

    @Test
    void requestLoan_shouldCreatePendingLoan() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(10L);
            return loan;
        });

        LoanResponseDTO response = loanService.requestLoan(loanRequest, "user@test.com");

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.amount()).isEqualByComparingTo("5000.00");
        assertThat(response.termMonths()).isEqualTo(12);
        assertThat(response.status()).isEqualTo(LoanStatus.PENDING);
        assertThat(response.userEmail()).isEqualTo("user@test.com");
    }

    @Test
    void requestLoan_shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.requestLoan(loanRequest, "unknown@test.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Usuario no encontrado");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void approveLoan_shouldChangeStatusToApproved() {
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));
        when(loanRepository.save(pendingLoan)).thenReturn(pendingLoan);

        LoanResponseDTO response = loanService.approveLoan(10L);

        assertThat(response.status()).isEqualTo(LoanStatus.APPROVED);
        verify(loanRepository).save(pendingLoan);
    }

    @Test
    void rejectLoan_shouldChangeStatusToRejected() {
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));
        when(loanRepository.save(pendingLoan)).thenReturn(pendingLoan);

        LoanResponseDTO response = loanService.rejectLoan(10L);

        assertThat(response.status()).isEqualTo(LoanStatus.REJECTED);
        verify(loanRepository).save(pendingLoan);
    }

    @Test
    void approveLoan_shouldThrowWhenLoanIsNotPending() {
        pendingLoan.setStatus(LoanStatus.APPROVED);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThatThrownBy(() -> loanService.approveLoan(10L))
                .isInstanceOf(InvalidLoanStateException.class)
                .hasMessageContaining("aprobar");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void rejectLoan_shouldThrowWhenLoanIsNotPending() {
        pendingLoan.setStatus(LoanStatus.REJECTED);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThatThrownBy(() -> loanService.rejectLoan(10L))
                .isInstanceOf(InvalidLoanStateException.class)
                .hasMessageContaining("rechazar");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void updateLoan_shouldThrowWhenUserIsNotOwner() {
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThatThrownBy(() -> loanService.updateLoan(10L, loanRequest, "other@test.com"))
                .isInstanceOf(InvalidLoanStateException.class)
                .hasMessage("No tiene permiso para operar sobre este préstamo");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void updateLoan_shouldThrowWhenLoanIsNotPending() {
        pendingLoan.setStatus(LoanStatus.APPROVED);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(pendingLoan));

        assertThatThrownBy(() -> loanService.updateLoan(10L, loanRequest, "user@test.com"))
                .isInstanceOf(InvalidLoanStateException.class)
                .hasMessageContaining("modificar");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void getLoansByUser_shouldReturnUserLoans() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(loanRepository.findByUserId(1L)).thenReturn(java.util.List.of(pendingLoan));

        var loans = loanService.getLoansByUser("user@test.com");

        assertThat(loans).hasSize(1);
        assertThat(loans.get(0).status()).isEqualTo(LoanStatus.PENDING);
        assertThat(loans.get(0).userEmail()).isEqualTo("user@test.com");
    }
}
