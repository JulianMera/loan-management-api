package com.makertest.mytest.services;

import com.makertest.mytest.dto.LoanRequestDTO;
import com.makertest.mytest.dto.LoanResponseDTO;
import com.makertest.mytest.exceptions.InvalidLoanStateException;
import com.makertest.mytest.exceptions.ResourceNotFoundException;
import com.makertest.mytest.models.Loan;
import com.makertest.mytest.models.User;
import com.makertest.mytest.models.enums.LoanStatus;
import com.makertest.mytest.repositories.LoanRepository;
import com.makertest.mytest.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "loansByUser", allEntries = true),
            @CacheEvict(value = "pendingLoans", allEntries = true),
            @CacheEvict(value = "allLoans", allEntries = true)
    })
    public LoanResponseDTO requestLoan(LoanRequestDTO loanRequestDTO, String userEmail) {
        User user = findUserByEmail(userEmail);

        Loan loan = Loan.builder()
                .amount(loanRequestDTO.amount())
                .termMonths(loanRequestDTO.termMonths())
                .status(LoanStatus.PENDING)
                .user(user)
                .build();

        return mapToResponseDTO(loanRepository.save(loan));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "loanById", key = "#loanId")
    public LoanResponseDTO getLoanById(Long loanId) {
        return mapToResponseDTO(findLoanById(loanId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("allLoans")
    public List<LoanResponseDTO> getAllLoans() {
        return loanRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "loanById", key = "#loanId"),
            @CacheEvict(value = "loansByUser", allEntries = true),
            @CacheEvict(value = "pendingLoans", allEntries = true),
            @CacheEvict(value = "allLoans", allEntries = true)
    })
    public LoanResponseDTO updateLoan(Long loanId, LoanRequestDTO loanRequestDTO, String userEmail) {
        Loan loan = findLoanById(loanId);
        validateLoanOwner(loan, userEmail);
        validatePendingStatus(loan, "modificar");

        loan.setAmount(loanRequestDTO.amount());
        loan.setTermMonths(loanRequestDTO.termMonths());

        return mapToResponseDTO(loanRepository.save(loan));
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "loanById", key = "#loanId"),
            @CacheEvict(value = "loansByUser", allEntries = true),
            @CacheEvict(value = "pendingLoans", allEntries = true),
            @CacheEvict(value = "allLoans", allEntries = true)
    })
    public void deleteLoan(Long loanId, String userEmail) {
        Loan loan = findLoanById(loanId);
        validateLoanOwner(loan, userEmail);
        validatePendingStatus(loan, "eliminar");

        loanRepository.delete(loan);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "loanById", key = "#loanId"),
            @CacheEvict(value = "loansByUser", allEntries = true),
            @CacheEvict(value = "pendingLoans", allEntries = true),
            @CacheEvict(value = "allLoans", allEntries = true)
    })
    public LoanResponseDTO approveLoan(Long loanId) {
        Loan loan = findLoanById(loanId);
        validatePendingStatus(loan, "aprobar");
        loan.setStatus(LoanStatus.APPROVED);
        return mapToResponseDTO(loanRepository.save(loan));
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "loanById", key = "#loanId"),
            @CacheEvict(value = "loansByUser", allEntries = true),
            @CacheEvict(value = "pendingLoans", allEntries = true),
            @CacheEvict(value = "allLoans", allEntries = true)
    })
    public LoanResponseDTO rejectLoan(Long loanId) {
        Loan loan = findLoanById(loanId);
        validatePendingStatus(loan, "rechazar");
        loan.setStatus(LoanStatus.REJECTED);
        return mapToResponseDTO(loanRepository.save(loan));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "loansByUser", key = "#userEmail")
    public List<LoanResponseDTO> getLoansByUser(String userEmail) {
        User user = findUserByEmail(userEmail);

        return loanRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("pendingLoans")
    public List<LoanResponseDTO> getAllPendingLoans() {
        return loanRepository.findByStatus(LoanStatus.PENDING)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private User findUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private Loan findLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado"));
    }

    private void validateLoanOwner(Loan loan, String userEmail) {
        if (!loan.getUser().getEmail().equals(userEmail)) {
            throw new InvalidLoanStateException("No tiene permiso para operar sobre este préstamo");
        }
    }

    private void validatePendingStatus(Loan loan, String action) {
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new InvalidLoanStateException(
                    "Solo se pueden " + action + " préstamos en estado PENDING. Estado actual: " + loan.getStatus());
        }
    }

    private LoanResponseDTO mapToResponseDTO(Loan loan) {
        return new LoanResponseDTO(
                loan.getId(),
                loan.getAmount(),
                loan.getTermMonths(),
                loan.getStatus(),
                loan.getUser().getEmail()
        );
    }
}
