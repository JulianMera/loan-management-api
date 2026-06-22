package com.makertest.mytest.controllers;

import com.makertest.mytest.dto.LoanRequestDTO;
import com.makertest.mytest.dto.LoanResponseDTO;
import com.makertest.mytest.security.SecurityUtils;
import com.makertest.mytest.services.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/request")
    public ResponseEntity<LoanResponseDTO> requestLoan(@Valid @RequestBody LoanRequestDTO loanRequest) {
        return new ResponseEntity<>(loanService.requestLoan(loanRequest, SecurityUtils.getCurrentUserEmail()), HttpStatus.CREATED);
    }

    @GetMapping("/my-loans")
    public ResponseEntity<List<LoanResponseDTO>> getMyLoans() {
        return ResponseEntity.ok(loanService.getLoansByUser(SecurityUtils.getCurrentUserEmail()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LoanResponseDTO>> getPendingLoans() {
        return ResponseEntity.ok(loanService.getAllPendingLoans());
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.getLoanById(loanId));
    }

    @GetMapping
    public ResponseEntity<List<LoanResponseDTO>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @PutMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> updateLoan(
            @PathVariable Long loanId,
            @Valid @RequestBody LoanRequestDTO loanRequest) {
        return ResponseEntity.ok(loanService.updateLoan(loanId, loanRequest, SecurityUtils.getCurrentUserEmail()));
    }

    @DeleteMapping("/{loanId}")
    public ResponseEntity<Void> deleteLoan(@PathVariable Long loanId) {
        loanService.deleteLoan(loanId, SecurityUtils.getCurrentUserEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{loanId}/approve")
    public ResponseEntity<LoanResponseDTO> approveLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.approveLoan(loanId));
    }

    @PostMapping("/{loanId}/reject")
    public ResponseEntity<LoanResponseDTO> rejectLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.rejectLoan(loanId));
    }
}
