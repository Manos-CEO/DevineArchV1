package com.churchdevinearch.service;

import com.churchdevinearch.dto.ExpenseDtos;
import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final FinanceService financeService;

    public ExpenseService(FinanceService financeService) {
        this.financeService = financeService;
    }

    public List<ExpenseDtos.ExpenseResponse> getAllExpenses() {
        return financeService.getExpenseVouchers().stream()
                .map(this::toExpenseResponse)
                .toList();
    }

    public List<ExpenseDtos.ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        return financeService.getExpenseVouchers().stream()
                .filter(voucher -> !voucher.voucherDate().isBefore(startDate) && !voucher.voucherDate().isAfter(endDate))
                .map(this::toExpenseResponse)
                .toList();
    }

    public ExpenseDtos.ExpenseResponse getExpenseById(Long id) {
        return toExpenseResponse(resolveExpense(id));
    }

    public ExpenseDtos.ExpenseResponse createExpense(ExpenseDtos.ExpenseRequest request) {
        return toExpenseResponse(financeService.createExpenseVoucher(request));
    }

    public void deleteExpense(Long id) {
        resolveExpense(id);
        financeService.deleteVoucher(id);
    }

    private FinanceDtos.VoucherResponse resolveExpense(Long id) {
        return financeService.getExpenseVouchers().stream()
                .filter(voucher -> voucher.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found."));
    }

    private ExpenseDtos.ExpenseResponse toExpenseResponse(FinanceDtos.VoucherResponse voucher) {
        return new ExpenseDtos.ExpenseResponse(
                voucher.id(),
                voucher.category(),
                voucher.totalAmount(),
                voucher.description(),
                voucher.reference(),
                voucher.voucherDate(),
                voucher.auditInfo());
    }
}
