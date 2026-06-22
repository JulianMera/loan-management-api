package com.makertest.mytest.services;

import com.makertest.mytest.dto.LoanRequestDTO;
import com.makertest.mytest.dto.LoanResponseDTO;
import java.util.List;

public interface LoanService {
    LoanResponseDTO requestLoan(LoanRequestDTO loanRequestDTO, String userEmail);
    LoanResponseDTO getLoanById(Long loanId);
    List<LoanResponseDTO> getAllLoans();
    LoanResponseDTO updateLoan(Long loanId, LoanRequestDTO loanRequestDTO, String userEmail);
    void deleteLoan(Long loanId, String userEmail);
    LoanResponseDTO approveLoan(Long loanId);
    LoanResponseDTO rejectLoan(Long loanId);
    List<LoanResponseDTO> getLoansByUser(String userEmail);
    List<LoanResponseDTO> getAllPendingLoans();
}
