package com.churchdevinearch.dto;

import com.churchdevinearch.entity.FinanceAutomationRuleType;
import com.churchdevinearch.entity.FinanceRecurrenceFrequency;
import com.churchdevinearch.entity.FinanceVoucherType;
import com.churchdevinearch.entity.LedgerAccountType;
import com.churchdevinearch.entity.LedgerEntrySide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class FinanceDtos {
    private FinanceDtos() {
    }

    public record LedgerAccountResponse(
            Long id,
            String code,
            String name,
            LedgerAccountType accountType,
            boolean systemAccount,
            CommonDtos.AuditInfo auditInfo) {
    }

    public record LedgerEntryRequest(
            @NotNull Long accountId,
            @NotNull LedgerEntrySide side,
            @NotNull @Positive BigDecimal amount,
            String lineDescription) {
    }

    public record LedgerEntryResponse(
            Long id,
            LedgerEntrySide side,
            BigDecimal amount,
            String lineDescription,
            LedgerAccountResponse account,
            CommonDtos.AuditInfo auditInfo) {
    }

    public record VoucherRequest(
            @NotNull FinanceVoucherType voucherType,
            @NotNull LocalDate voucherDate,
            String reference,
            String description,
            String category,
            String paymentMethod,
            Long memberId,
            Long churchId,
            Long branchId,
            @NotEmpty List<@Valid LedgerEntryRequest> entries) {
    }

    public record VoucherResponse(
            Long id,
            String voucherNumber,
            FinanceVoucherType voucherType,
            LocalDate voucherDate,
            String reference,
            String description,
            String category,
            String paymentMethod,
            CommonDtos.MemberSummary member,
            CommonDtos.HierarchySummary church,
            CommonDtos.HierarchySummary branch,
            BigDecimal totalAmount,
            List<LedgerEntryResponse> entries,
            CommonDtos.AuditInfo auditInfo) {
    }

    public record FinanceSummaryResponse(
            BigDecimal collectionTotal,
            BigDecimal expenseTotal,
            BigDecimal netMovement,
            BigDecimal averageCollection,
            long voucherCount,
            long activeRuleCount) {
    }

    public record FinanceTrendPoint(
            String period,
            BigDecimal collections,
            BigDecimal expenses) {
    }

    public record FinanceCategoryBreakdown(
            String category,
            BigDecimal amount) {
    }

    public record AutomationRuleRequest(
            @NotBlank String ruleName,
            @NotNull FinanceAutomationRuleType ruleType,
            String matchValue,
            @NotNull FinanceVoucherType voucherType,
            String descriptionTemplate,
            String referenceTemplate,
            String paymentMethod,
            @Positive BigDecimal fixedAmount,
            @NotNull Long debitAccountId,
            @NotNull Long creditAccountId,
            FinanceRecurrenceFrequency recurrenceFrequency,
            LocalDate nextRunDate,
            boolean active,
            Long memberId,
            Long churchId,
            Long branchId) {
    }

    public record AutomationRuleResponse(
            Long id,
            String ruleName,
            FinanceAutomationRuleType ruleType,
            String matchValue,
            FinanceVoucherType voucherType,
            String descriptionTemplate,
            String referenceTemplate,
            String paymentMethod,
            BigDecimal fixedAmount,
            FinanceRecurrenceFrequency recurrenceFrequency,
            LocalDate nextRunDate,
            boolean active,
            CommonDtos.MemberSummary member,
            CommonDtos.HierarchySummary church,
            CommonDtos.HierarchySummary branch,
            LedgerAccountResponse debitAccount,
            LedgerAccountResponse creditAccount,
            CommonDtos.AuditInfo auditInfo) {
    }

    public record FinanceOverviewResponse(
            FinanceSummaryResponse summary,
            List<FinanceTrendPoint> monthlyTrend,
            List<FinanceCategoryBreakdown> categoryBreakdown,
            List<VoucherResponse> recentVouchers,
            List<LedgerAccountResponse> accounts,
            List<AutomationRuleResponse> automationRules) {
    }
}
