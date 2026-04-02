package com.churchdevinearch.controller;

import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.service.FinanceService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_SECRETARY','ROLE_TREASURER')")
    public FinanceDtos.FinanceOverviewResponse getOverview() {
        return financeService.getOverview();
    }

    @GetMapping("/accounts")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_SECRETARY','ROLE_TREASURER')")
    public List<FinanceDtos.LedgerAccountResponse> getAccounts() {
        return financeService.getAccounts();
    }

    @GetMapping("/vouchers")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_SECRETARY','ROLE_TREASURER')")
    public List<FinanceDtos.VoucherResponse> getVouchers() {
        return financeService.getVouchers();
    }

    @PostMapping("/vouchers")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_TREASURER')")
    public FinanceDtos.VoucherResponse createVoucher(@Valid @RequestBody FinanceDtos.VoucherRequest request) {
        return financeService.createVoucher(request);
    }

    @PutMapping("/vouchers/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_TREASURER')")
    public FinanceDtos.VoucherResponse updateVoucher(@PathVariable Long id, @Valid @RequestBody FinanceDtos.VoucherRequest request) {
        return financeService.updateVoucher(id, request);
    }

    @DeleteMapping("/vouchers/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_TREASURER')")
    public void deleteVoucher(@PathVariable Long id) {
        financeService.deleteVoucher(id);
    }

    @GetMapping("/automation-rules")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_SECRETARY','ROLE_TREASURER')")
    public List<FinanceDtos.AutomationRuleResponse> getAutomationRules() {
        return financeService.getAutomationRules();
    }

    @PostMapping("/automation-rules")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_TREASURER')")
    public FinanceDtos.AutomationRuleResponse createAutomationRule(@Valid @RequestBody FinanceDtos.AutomationRuleRequest request) {
        return financeService.createAutomationRule(request);
    }

    @PutMapping("/automation-rules/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_TREASURER')")
    public FinanceDtos.AutomationRuleResponse updateAutomationRule(@PathVariable Long id, @Valid @RequestBody FinanceDtos.AutomationRuleRequest request) {
        return financeService.updateAutomationRule(id, request);
    }

    @DeleteMapping("/automation-rules/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_TREASURER')")
    public void deleteAutomationRule(@PathVariable Long id) {
        financeService.deleteAutomationRule(id);
    }
}
