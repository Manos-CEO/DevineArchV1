package com.churchdevinearch.service;

import com.churchdevinearch.dto.DonationDtos;
import com.churchdevinearch.dto.ExpenseDtos;
import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.entity.*;
import com.churchdevinearch.exception.BadRequestException;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.*;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FinanceService {

    private static final String CASH_ACCOUNT_CODE = "ASSET_CASH";
    private static final String BANK_ACCOUNT_CODE = "ASSET_BANK";
    private static final String DONATION_INCOME_ACCOUNT_CODE = "INCOME_GENERAL_OFFERING";
    private static final String OPERATIONS_EXPENSE_ACCOUNT_CODE = "EXPENSE_OPERATIONS";
    private static final String EQUITY_ACCOUNT_CODE = "EQUITY_UNRESTRICTED";

    private final FinanceVoucherRepository financeVoucherRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final FinanceAutomationRuleRepository financeAutomationRuleRepository;
    private final TenantRepository tenantRepository;
    private final MemberRepository memberRepository;
    private final ChurchRepository churchRepository;
    private final BranchRepository branchRepository;
    private final CurrentRequestService currentRequestService;
    private final HierarchyScopeService hierarchyScopeService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final AuditLogRepository auditLogRepository;

    public FinanceService(
            FinanceVoucherRepository financeVoucherRepository,
            LedgerEntryRepository ledgerEntryRepository,
            LedgerAccountRepository ledgerAccountRepository,
            FinanceAutomationRuleRepository financeAutomationRuleRepository,
            TenantRepository tenantRepository,
            MemberRepository memberRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            CurrentRequestService currentRequestService,
            HierarchyScopeService hierarchyScopeService,
            DtoMapper dtoMapper,
            AuditService auditService,
            AuditLogRepository auditLogRepository) {
        this.financeVoucherRepository = financeVoucherRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.financeAutomationRuleRepository = financeAutomationRuleRepository;
        this.tenantRepository = tenantRepository;
        this.memberRepository = memberRepository;
        this.churchRepository = churchRepository;
        this.branchRepository = branchRepository;
        this.currentRequestService = currentRequestService;
        this.hierarchyScopeService = hierarchyScopeService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public FinanceDtos.FinanceOverviewResponse getOverview() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);

        List<FinanceVoucher> vouchers = scopedVouchers(financeVoucherRepository.findByTenantIdOrderByVoucherDateDescIdDesc(tenant.getId()));
        Map<Long, List<LedgerEntry>> entryMap = vouchers.stream()
                .collect(Collectors.toMap(FinanceVoucher::getId, voucher -> ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId())));
        List<FinanceAutomationRule> rules = scopedRules(financeAutomationRuleRepository.findByTenantIdOrderByRuleNameAsc(tenant.getId()));
        List<LedgerAccount> accounts = ledgerAccountRepository.findByTenantIdOrderByAccountTypeAscNameAsc(tenant.getId());

        BigDecimal collectionTotal = sumVoucherTotals(vouchers, entryMap, FinanceVoucherType.DONATION);
        BigDecimal expenseTotal = sumVoucherTotals(vouchers, entryMap, FinanceVoucherType.EXPENSE);
        List<FinanceVoucher> collectionVouchers = vouchers.stream()
                .filter(voucher -> voucher.getVoucherType() == FinanceVoucherType.DONATION)
                .toList();
        BigDecimal averageCollection = collectionVouchers.isEmpty()
                ? BigDecimal.ZERO
                : collectionTotal.divide(BigDecimal.valueOf(collectionVouchers.size()), 2, java.math.RoundingMode.HALF_UP);

        return new FinanceDtos.FinanceOverviewResponse(
                new FinanceDtos.FinanceSummaryResponse(
                        collectionTotal,
                        expenseTotal,
                        collectionTotal.subtract(expenseTotal),
                        averageCollection,
                        vouchers.size(),
                        rules.stream().filter(FinanceAutomationRule::isActive).count()),
                buildMonthlyTrend(vouchers, entryMap),
                buildCategoryBreakdown(vouchers, entryMap),
                vouchers.stream().limit(20).map(voucher -> voucherResponse(voucher, entryMap.get(voucher.getId()))).toList(),
                accounts.stream().map(this::accountResponse).toList(),
                rules.stream().map(this::automationRuleResponse).toList());
    }

    @Transactional(readOnly = true)
    public List<FinanceDtos.LedgerAccountResponse> getAccounts() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        return ledgerAccountRepository.findByTenantIdOrderByAccountTypeAscNameAsc(tenant.getId()).stream()
                .map(this::accountResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FinanceDtos.VoucherResponse> getVouchers() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        return scopedVouchers(financeVoucherRepository.findByTenantIdOrderByVoucherDateDescIdDesc(tenant.getId())).stream()
                .map(voucher -> voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId())))
                .toList();
    }

    @Transactional
    public FinanceDtos.VoucherResponse createVoucher(FinanceDtos.VoucherRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        User actor = currentRequestService.currentUser();
        FinanceVoucher voucher = createVoucherInternal(tenant, actor, request, true, "Created finance voucher " + request.voucherType());
        return voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId()));
    }

    @Transactional
    public FinanceDtos.VoucherResponse updateVoucher(Long id, FinanceDtos.VoucherRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        FinanceVoucher voucher = resolveScopedVoucher(id);
        User actor = currentRequestService.currentUser();
        applyVoucherRequest(voucher, request, tenant, actor);
        FinanceVoucher saved = financeVoucherRepository.save(voucher);
        ledgerEntryRepository.deleteByVoucherIdAndTenantId(saved.getId(), tenant.getId());
        saveEntries(saved, request.entries(), tenant);
        auditService.record("UPDATE", "FinanceVoucher", saved.getId(), "Updated finance voucher " + saved.getVoucherNumber(), null);
        return voucherResponse(saved, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(saved.getId(), tenant.getId()));
    }

    @Transactional
    public void deleteVoucher(Long id) {
        Tenant tenant = resolveCurrentTenant();
        FinanceVoucher voucher = resolveScopedVoucher(id);
        ledgerEntryRepository.deleteByVoucherIdAndTenantId(voucher.getId(), tenant.getId());
        financeVoucherRepository.delete(voucher);
        auditService.record("DELETE", "FinanceVoucher", voucher.getId(), "Deleted finance voucher " + voucher.getVoucherNumber(), null);
    }

    @Transactional(readOnly = true)
    public List<FinanceDtos.AutomationRuleResponse> getAutomationRules() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        return scopedRules(financeAutomationRuleRepository.findByTenantIdOrderByRuleNameAsc(tenant.getId())).stream()
                .map(this::automationRuleResponse)
                .toList();
    }

    @Transactional
    public FinanceDtos.AutomationRuleResponse createAutomationRule(FinanceDtos.AutomationRuleRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        FinanceAutomationRule rule = new FinanceAutomationRule();
        rule.setTenant(tenant);
        rule.setCreatedByUser(currentRequestService.currentUser());
        applyAutomationRuleRequest(rule, request, tenant);
        FinanceAutomationRule saved = financeAutomationRuleRepository.save(rule);
        auditService.record("CREATE", "FinanceAutomationRule", saved.getId(), "Created automation rule " + saved.getRuleName(), null);
        return automationRuleResponse(saved);
    }

    @Transactional
    public FinanceDtos.AutomationRuleResponse updateAutomationRule(Long id, FinanceDtos.AutomationRuleRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        FinanceAutomationRule rule = resolveScopedAutomationRule(id);
        applyAutomationRuleRequest(rule, request, tenant);
        FinanceAutomationRule saved = financeAutomationRuleRepository.save(rule);
        auditService.record("UPDATE", "FinanceAutomationRule", saved.getId(), "Updated automation rule " + saved.getRuleName(), null);
        return automationRuleResponse(saved);
    }

    @Transactional
    public void deleteAutomationRule(Long id) {
        FinanceAutomationRule rule = resolveScopedAutomationRule(id);
        financeAutomationRuleRepository.delete(rule);
        auditService.record("DELETE", "FinanceAutomationRule", id, "Deleted automation rule " + rule.getRuleName(), null);
    }

    @Transactional(readOnly = true)
    public List<FinanceDtos.VoucherResponse> getDonationVouchers() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        return scopedVouchers(financeVoucherRepository.findByTenantIdAndVoucherTypeOrderByVoucherDateDescIdDesc(tenant.getId(), FinanceVoucherType.DONATION)).stream()
                .map(voucher -> voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FinanceDtos.VoucherResponse> getExpenseVouchers() {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        return scopedVouchers(financeVoucherRepository.findByTenantIdAndVoucherTypeOrderByVoucherDateDescIdDesc(tenant.getId(), FinanceVoucherType.EXPENSE)).stream()
                .map(voucher -> voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId())))
                .toList();
    }

    @Transactional
    public FinanceDtos.VoucherResponse createDonationVoucher(DonationDtos.DonationRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        User actor = currentRequestService.currentUser();
        Member member = resolveMember(request.memberId());
        FinanceAutomationRule rule = resolveMappingRule(tenant.getId(), FinanceAutomationRuleType.DONATION_MAPPING, request.type());
        LedgerAccount debitAccount = resolveLiquidityAccount(tenant.getId(), request.paymentMode(), rule.getDebitAccount());
        LedgerAccount creditAccount = rule.getCreditAccount();
        HierarchyScopeService.ResolvedHierarchy hierarchy = hierarchyScopeService.resolveHierarchy(
                member != null ? member.getChurch() : null,
                member != null ? member.getBranch() : null);
        FinanceDtos.VoucherRequest voucherRequest = new FinanceDtos.VoucherRequest(
                FinanceVoucherType.DONATION,
                request.date(),
                null,
                "Donation recorded via compatibility endpoint",
                request.type(),
                request.paymentMode(),
                member != null ? member.getId() : null,
                hierarchy.church() != null ? hierarchy.church().getId() : null,
                hierarchy.branch() != null ? hierarchy.branch().getId() : null,
                List.of(
                        new FinanceDtos.LedgerEntryRequest(debitAccount.getId(), LedgerEntrySide.DEBIT, request.amount(), "Incoming donation"),
                        new FinanceDtos.LedgerEntryRequest(creditAccount.getId(), LedgerEntrySide.CREDIT, request.amount(), request.type().trim())));
        FinanceVoucher voucher = createVoucherInternal(tenant, actor, voucherRequest, false, null);
        recordSystemAudit(tenant, actor, "CREATE", "FinanceVoucher", voucher.getId(), "Created donation voucher " + voucher.getVoucherNumber(), "{\"source\":\"donation-api\"}");
        return voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId()));
    }

    @Transactional
    public FinanceDtos.VoucherResponse createExpenseVoucher(ExpenseDtos.ExpenseRequest request) {
        Tenant tenant = resolveCurrentTenant();
        ensureFinanceSetup(tenant);
        User actor = currentRequestService.currentUser();
        FinanceAutomationRule rule = resolveMappingRule(tenant.getId(), FinanceAutomationRuleType.EXPENSE_MAPPING, request.category());
        LedgerAccount debitAccount = rule.getDebitAccount();
        LedgerAccount creditAccount = resolveLiquidityAccount(tenant.getId(), "Cash", rule.getCreditAccount());
        HierarchyScopeService.ResolvedHierarchy hierarchy = hierarchyScopeService.resolveHierarchy(null, null);
        FinanceDtos.VoucherRequest voucherRequest = new FinanceDtos.VoucherRequest(
                FinanceVoucherType.EXPENSE,
                request.date(),
                request.billPath(),
                request.description(),
                request.category(),
                "Cash",
                null,
                hierarchy.church() != null ? hierarchy.church().getId() : null,
                hierarchy.branch() != null ? hierarchy.branch().getId() : null,
                List.of(
                        new FinanceDtos.LedgerEntryRequest(debitAccount.getId(), LedgerEntrySide.DEBIT, request.amount(), request.category().trim()),
                        new FinanceDtos.LedgerEntryRequest(creditAccount.getId(), LedgerEntrySide.CREDIT, request.amount(), "Cash outflow")));
        FinanceVoucher voucher = createVoucherInternal(tenant, actor, voucherRequest, false, null);
        recordSystemAudit(tenant, actor, "CREATE", "FinanceVoucher", voucher.getId(), "Created expense voucher " + voucher.getVoucherNumber(), "{\"source\":\"expense-api\"}");
        return voucherResponse(voucher, ledgerEntryRepository.findByVoucherIdAndTenantIdOrderByIdAsc(voucher.getId(), tenant.getId()));
    }

    @Transactional
    @Scheduled(fixedDelayString = "${finance.automation.processing-delay-ms:60000}")
    public void processRecurringAutomationRules() {
        List<FinanceAutomationRule> dueRules = financeAutomationRuleRepository
                .findByRuleTypeAndActiveTrueAndNextRunDateLessThanEqualOrderByIdAsc(FinanceAutomationRuleType.RECURRING_VOUCHER, LocalDate.now());
        for (FinanceAutomationRule rule : dueRules) {
            Tenant tenant = rule.getTenant();
            ensureFinanceSetup(tenant);

            FinanceDtos.VoucherRequest voucherRequest = new FinanceDtos.VoucherRequest(
                    rule.getVoucherType(),
                    rule.getNextRunDate(),
                    applyTemplate(rule.getReferenceTemplate(), rule),
                    applyTemplate(rule.getDescriptionTemplate(), rule),
                    rule.getMatchValue(),
                    rule.getPaymentMethod(),
                    rule.getMember() != null ? rule.getMember().getId() : null,
                    rule.getChurch() != null ? rule.getChurch().getId() : null,
                    rule.getBranch() != null ? rule.getBranch().getId() : null,
                    List.of(
                            new FinanceDtos.LedgerEntryRequest(rule.getDebitAccount().getId(), LedgerEntrySide.DEBIT, rule.getFixedAmount(), rule.getRuleName()),
                            new FinanceDtos.LedgerEntryRequest(rule.getCreditAccount().getId(), LedgerEntrySide.CREDIT, rule.getFixedAmount(), rule.getRuleName())));

            FinanceVoucher voucher = createVoucherInternal(tenant, rule.getCreatedByUser(), voucherRequest, false, null);
            rule.setNextRunDate(nextRunDate(rule.getNextRunDate(), rule.getRecurrenceFrequency()));
            financeAutomationRuleRepository.save(rule);
            recordSystemAudit(tenant, rule.getCreatedByUser(), "AUTOMATION_RUN", "FinanceVoucher", voucher.getId(), "Executed recurring finance rule " + rule.getRuleName(), "{\"ruleId\":" + rule.getId() + "}");
        }
    }

    private FinanceVoucher createVoucherInternal(
            Tenant tenant,
            User actor,
            FinanceDtos.VoucherRequest request,
            boolean auditWithRequestContext,
            String auditSummary) {
        validateBalancedEntries(request.entries());
        FinanceVoucher voucher = new FinanceVoucher();
        voucher.setTenant(tenant);
        voucher.setCreatedByUser(actor);
        applyVoucherRequest(voucher, request, tenant, actor);
        FinanceVoucher saved = financeVoucherRepository.save(voucher);
        saveEntries(saved, request.entries(), tenant);
        if (auditWithRequestContext && auditSummary != null) {
            auditService.record("CREATE", "FinanceVoucher", saved.getId(), auditSummary, null);
        }
        return saved;
    }

    private void applyVoucherRequest(FinanceVoucher voucher, FinanceDtos.VoucherRequest request, Tenant tenant, User actor) {
        Church church = resolveChurch(request.churchId());
        Branch branch = resolveBranch(request.branchId());
        HierarchyScopeService.ResolvedHierarchy hierarchy = hierarchyScopeService.resolveHierarchy(church, branch);
        Member member = resolveMember(request.memberId());
        if (member != null) {
            hierarchyScopeService.ensureMemberMatchesHierarchy(member, hierarchy.church(), hierarchy.branch(), "Voucher member");
        }

        voucher.setTenant(tenant);
        voucher.setCreatedByUser(actor);
        voucher.setVoucherNumber(voucher.getVoucherNumber() == null ? nextVoucherNumber(request.voucherType()) : voucher.getVoucherNumber());
        voucher.setVoucherType(request.voucherType());
        voucher.setVoucherDate(request.voucherDate());
        voucher.setReference(trimToNull(request.reference()));
        voucher.setDescription(trimToNull(request.description()));
        voucher.setCategory(trimToNull(request.category()));
        voucher.setPaymentMethod(trimToNull(request.paymentMethod()));
        voucher.setMember(member);
        voucher.setChurch(hierarchy.church());
        voucher.setBranch(hierarchy.branch());
    }

    private void applyAutomationRuleRequest(FinanceAutomationRule rule, FinanceDtos.AutomationRuleRequest request, Tenant tenant) {
        LedgerAccount debitAccount = resolveAccount(request.debitAccountId(), tenant.getId());
        LedgerAccount creditAccount = resolveAccount(request.creditAccountId(), tenant.getId());
        Church church = resolveChurch(request.churchId());
        Branch branch = resolveBranch(request.branchId());
        HierarchyScopeService.ResolvedHierarchy hierarchy = hierarchyScopeService.resolveHierarchy(church, branch);
        Member member = resolveMember(request.memberId());
        if (member != null) {
            hierarchyScopeService.ensureMemberMatchesHierarchy(member, hierarchy.church(), hierarchy.branch(), "Automation rule member");
        }

        if (request.ruleType() == FinanceAutomationRuleType.RECURRING_VOUCHER) {
            if (request.fixedAmount() == null || request.recurrenceFrequency() == null || request.nextRunDate() == null) {
                throw new BadRequestException("Recurring automation rules require fixed amount, recurrence frequency, and next run date.");
            }
        }

        if (request.ruleType() != FinanceAutomationRuleType.RECURRING_VOUCHER
                && (request.matchValue() == null || request.matchValue().isBlank())) {
            throw new BadRequestException("Mapping rules require a match value. Use * for a default mapping.");
        }

        rule.setTenant(tenant);
        if (rule.getCreatedByUser() == null) {
            rule.setCreatedByUser(currentRequestService.currentUser());
        }
        rule.setRuleName(request.ruleName().trim());
        rule.setRuleType(request.ruleType());
        rule.setMatchValue(trimToNull(request.matchValue()));
        rule.setVoucherType(request.voucherType());
        rule.setDescriptionTemplate(trimToNull(request.descriptionTemplate()));
        rule.setReferenceTemplate(trimToNull(request.referenceTemplate()));
        rule.setPaymentMethod(trimToNull(request.paymentMethod()));
        rule.setFixedAmount(request.fixedAmount());
        rule.setRecurrenceFrequency(request.recurrenceFrequency());
        rule.setNextRunDate(request.nextRunDate());
        rule.setActive(request.active());
        rule.setDebitAccount(debitAccount);
        rule.setCreditAccount(creditAccount);
        rule.setMember(member);
        rule.setChurch(hierarchy.church());
        rule.setBranch(hierarchy.branch());
    }

    private void saveEntries(FinanceVoucher voucher, List<FinanceDtos.LedgerEntryRequest> entryRequests, Tenant tenant) {
        for (FinanceDtos.LedgerEntryRequest entryRequest : entryRequests) {
            LedgerEntry entry = new LedgerEntry();
            entry.setTenant(tenant);
            entry.setVoucher(voucher);
            entry.setAccount(resolveAccount(entryRequest.accountId(), tenant.getId()));
            entry.setSide(entryRequest.side());
            entry.setAmount(entryRequest.amount());
            entry.setLineDescription(trimToNull(entryRequest.lineDescription()));
            ledgerEntryRepository.save(entry);
        }
    }

    private void ensureFinanceSetup(Tenant tenant) {
        ensureDefaultAccount(tenant, CASH_ACCOUNT_CODE, "Cash on Hand", LedgerAccountType.ASSET);
        ensureDefaultAccount(tenant, BANK_ACCOUNT_CODE, "Bank Account", LedgerAccountType.ASSET);
        ensureDefaultAccount(tenant, DONATION_INCOME_ACCOUNT_CODE, "General Offering Income", LedgerAccountType.INCOME);
        ensureDefaultAccount(tenant, OPERATIONS_EXPENSE_ACCOUNT_CODE, "Operations Expense", LedgerAccountType.EXPENSE);
        ensureDefaultAccount(tenant, EQUITY_ACCOUNT_CODE, "Unrestricted Fund Balance", LedgerAccountType.EQUITY);
        ensureDefaultRules(tenant);
    }

    private void ensureDefaultRules(Tenant tenant) {
        List<FinanceAutomationRule> existingRules = financeAutomationRuleRepository.findByTenantIdOrderByRuleNameAsc(tenant.getId());
        boolean hasDonationRule = existingRules.stream().anyMatch(rule -> "Default donation mapping".equalsIgnoreCase(rule.getRuleName()));
        boolean hasExpenseRule = existingRules.stream().anyMatch(rule -> "Default expense mapping".equalsIgnoreCase(rule.getRuleName()));

        if (!hasDonationRule) {
            FinanceAutomationRule rule = new FinanceAutomationRule();
            rule.setTenant(tenant);
            rule.setRuleName("Default donation mapping");
            rule.setRuleType(FinanceAutomationRuleType.DONATION_MAPPING);
            rule.setMatchValue("*");
            rule.setVoucherType(FinanceVoucherType.DONATION);
            rule.setDescriptionTemplate("Donation posted from finance workflow");
            rule.setDebitAccount(resolveAccountByCode(tenant.getId(), CASH_ACCOUNT_CODE));
            rule.setCreditAccount(resolveAccountByCode(tenant.getId(), DONATION_INCOME_ACCOUNT_CODE));
            financeAutomationRuleRepository.save(rule);
        }

        if (!hasExpenseRule) {
            FinanceAutomationRule rule = new FinanceAutomationRule();
            rule.setTenant(tenant);
            rule.setRuleName("Default expense mapping");
            rule.setRuleType(FinanceAutomationRuleType.EXPENSE_MAPPING);
            rule.setMatchValue("*");
            rule.setVoucherType(FinanceVoucherType.EXPENSE);
            rule.setDescriptionTemplate("Expense posted from finance workflow");
            rule.setDebitAccount(resolveAccountByCode(tenant.getId(), OPERATIONS_EXPENSE_ACCOUNT_CODE));
            rule.setCreditAccount(resolveAccountByCode(tenant.getId(), CASH_ACCOUNT_CODE));
            financeAutomationRuleRepository.save(rule);
        }
    }

    private void ensureDefaultAccount(Tenant tenant, String code, String name, LedgerAccountType accountType) {
        if (ledgerAccountRepository.findByTenantIdAndCode(tenant.getId(), code).isPresent()) {
            return;
        }

        LedgerAccount account = new LedgerAccount();
        account.setTenant(tenant);
        account.setCode(code);
        account.setName(name);
        account.setAccountType(accountType);
        account.setSystemAccount(true);
        ledgerAccountRepository.save(account);
    }

    private List<FinanceVoucher> scopedVouchers(List<FinanceVoucher> vouchers) {
        return vouchers.stream()
                .filter(this::canAccessVoucher)
                .toList();
    }

    private List<FinanceAutomationRule> scopedRules(List<FinanceAutomationRule> rules) {
        return rules.stream()
                .filter(this::canAccessRule)
                .toList();
    }

    private boolean canAccessVoucher(FinanceVoucher voucher) {
        if (voucher.getBranch() != null) {
            return hierarchyScopeService.canAccessBranch(voucher.getBranch());
        }
        if (voucher.getChurch() != null) {
            return hierarchyScopeService.canAccessChurch(voucher.getChurch());
        }
        if (voucher.getMember() != null) {
            return hierarchyScopeService.canAccessMember(voucher.getMember());
        }
        User user = currentRequestService.currentUser();
        return user.getDiocese() == null && user.getChurch() == null && user.getBranch() == null;
    }

    private boolean canAccessRule(FinanceAutomationRule rule) {
        if (rule.getBranch() != null) {
            return hierarchyScopeService.canAccessBranch(rule.getBranch());
        }
        if (rule.getChurch() != null) {
            return hierarchyScopeService.canAccessChurch(rule.getChurch());
        }
        if (rule.getMember() != null) {
            return hierarchyScopeService.canAccessMember(rule.getMember());
        }
        User user = currentRequestService.currentUser();
        return user.getDiocese() == null && user.getChurch() == null && user.getBranch() == null;
    }

    private FinanceVoucher resolveScopedVoucher(Long id) {
        FinanceVoucher voucher = financeVoucherRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Finance voucher not found."));
        if (!canAccessVoucher(voucher)) {
            throw new BadRequestException("Finance voucher is outside the current user's scope.");
        }
        return voucher;
    }

    private FinanceAutomationRule resolveScopedAutomationRule(Long id) {
        FinanceAutomationRule rule = financeAutomationRuleRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found."));
        if (!canAccessRule(rule)) {
            throw new BadRequestException("Automation rule is outside the current user's scope.");
        }
        return rule;
    }

    private LedgerAccount resolveAccount(Long accountId, Long tenantId) {
        return ledgerAccountRepository.findByIdAndTenantId(accountId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger account not found."));
    }

    private LedgerAccount resolveAccountByCode(Long tenantId, String code) {
        return ledgerAccountRepository.findByTenantIdAndCode(tenantId, code)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger account not found for code " + code));
    }

    private FinanceAutomationRule resolveMappingRule(Long tenantId, FinanceAutomationRuleType ruleType, String matchValue) {
        return scopedRules(financeAutomationRuleRepository.findByTenantIdAndRuleTypeAndActiveTrueOrderByRuleNameAsc(tenantId, ruleType)).stream()
                .sorted(Comparator.comparing(rule -> isWildcard(rule.getMatchValue())))
                .filter(rule -> matchesRule(rule.getMatchValue(), matchValue))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("No active automation rule matches finance request."));
    }

    private boolean matchesRule(String ruleValue, String requestedValue) {
        if (isWildcard(ruleValue)) {
            return true;
        }
        return ruleValue != null && requestedValue != null && ruleValue.equalsIgnoreCase(requestedValue.trim());
    }

    private boolean isWildcard(String ruleValue) {
        return ruleValue == null || ruleValue.isBlank() || "*".equals(ruleValue.trim());
    }

    private LedgerAccount resolveLiquidityAccount(Long tenantId, String paymentMethod, LedgerAccount defaultAccount) {
        if (paymentMethod == null) {
            return defaultAccount;
        }

        String normalized = paymentMethod.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("bank") || normalized.contains("transfer") || normalized.contains("card") || normalized.contains("online")) {
            return resolveAccountByCode(tenantId, BANK_ACCOUNT_CODE);
        }
        return defaultAccount;
    }

    private Member resolveMember(Long memberId) {
        if (memberId == null) {
            return null;
        }
        Member member = memberRepository.findByIdAndTenantId(memberId, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found."));
        hierarchyScopeService.ensureAccessibleMember(member);
        return member;
    }

    private Church resolveChurch(Long churchId) {
        if (churchId == null) {
            return null;
        }
        Church church = churchRepository.findByIdAndTenantId(churchId, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Church not found."));
        hierarchyScopeService.ensureAccessibleChurch(church);
        return church;
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            return null;
        }
        Branch branch = branchRepository.findByIdAndTenantId(branchId, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found."));
        hierarchyScopeService.ensureAccessibleBranch(branch);
        return branch;
    }

    private Tenant resolveCurrentTenant() {
        return tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));
    }

    private void validateBalancedEntries(List<FinanceDtos.LedgerEntryRequest> entries) {
        if (entries.size() < 2) {
            throw new BadRequestException("A finance voucher requires at least two ledger entries.");
        }

        BigDecimal debitTotal = entries.stream()
                .filter(entry -> entry.side() == LedgerEntrySide.DEBIT)
                .map(FinanceDtos.LedgerEntryRequest::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal creditTotal = entries.stream()
                .filter(entry -> entry.side() == LedgerEntrySide.CREDIT)
                .map(FinanceDtos.LedgerEntryRequest::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (debitTotal.compareTo(BigDecimal.ZERO) <= 0 || creditTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Voucher entries must include both debit and credit amounts.");
        }
        if (debitTotal.compareTo(creditTotal) != 0) {
            throw new BadRequestException("Voucher entries must balance exactly.");
        }
    }

    private String nextVoucherNumber(FinanceVoucherType voucherType) {
        String prefix = switch (voucherType) {
            case DONATION -> "DON";
            case EXPENSE -> "EXP";
            case ADJUSTMENT -> "ADJ";
            case TRANSFER -> "TRF";
        };
        return prefix + "-" + DateTimeFormatter.BASIC_ISO_DATE.format(LocalDate.now()) + "-" + System.nanoTime();
    }

    private BigDecimal sumVoucherTotals(
            List<FinanceVoucher> vouchers,
            Map<Long, List<LedgerEntry>> entryMap,
            FinanceVoucherType voucherType) {
        return vouchers.stream()
                .filter(voucher -> voucher.getVoucherType() == voucherType)
                .map(voucher -> voucherTotal(entryMap.get(voucher.getId())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<FinanceDtos.FinanceTrendPoint> buildMonthlyTrend(
            List<FinanceVoucher> vouchers,
            Map<Long, List<LedgerEntry>> entryMap) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
        YearMonth current = YearMonth.now();
        return java.util.stream.IntStream.rangeClosed(0, 5)
                .mapToObj(offset -> current.minusMonths(5L - offset))
                .map(month -> {
                    List<FinanceVoucher> monthVouchers = vouchers.stream()
                            .filter(voucher -> YearMonth.from(voucher.getVoucherDate()).equals(month))
                            .toList();
                    BigDecimal collections = monthVouchers.stream()
                            .filter(voucher -> voucher.getVoucherType() == FinanceVoucherType.DONATION)
                            .map(voucher -> voucherTotal(entryMap.get(voucher.getId())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal expenses = monthVouchers.stream()
                            .filter(voucher -> voucher.getVoucherType() == FinanceVoucherType.EXPENSE)
                            .map(voucher -> voucherTotal(entryMap.get(voucher.getId())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new FinanceDtos.FinanceTrendPoint(month.format(formatter), collections, expenses);
                })
                .toList();
    }

    private List<FinanceDtos.FinanceCategoryBreakdown> buildCategoryBreakdown(
            List<FinanceVoucher> vouchers,
            Map<Long, List<LedgerEntry>> entryMap) {
        Map<String, BigDecimal> grouped = vouchers.stream()
                .collect(Collectors.groupingBy(
                        voucher -> trimToNull(voucher.getCategory()) != null ? voucher.getCategory() : voucher.getVoucherType().name(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                voucher -> voucherTotal(entryMap.get(voucher.getId())),
                                BigDecimal::add)));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(entry -> new FinanceDtos.FinanceCategoryBreakdown(entry.getKey(), entry.getValue()))
                .toList();
    }

    private BigDecimal voucherTotal(List<LedgerEntry> entries) {
        if (entries == null) {
            return BigDecimal.ZERO;
        }
        return entries.stream()
                .filter(entry -> entry.getSide() == LedgerEntrySide.DEBIT)
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private FinanceDtos.LedgerAccountResponse accountResponse(LedgerAccount account) {
        return new FinanceDtos.LedgerAccountResponse(
                account.getId(),
                account.getCode(),
                account.getName(),
                account.getAccountType(),
                account.isSystemAccount(),
                dtoMapper.auditInfo(account.getCreatedAt(), account.getUpdatedAt()));
    }

    private FinanceDtos.LedgerEntryResponse entryResponse(LedgerEntry entry) {
        return new FinanceDtos.LedgerEntryResponse(
                entry.getId(),
                entry.getSide(),
                entry.getAmount(),
                entry.getLineDescription(),
                accountResponse(entry.getAccount()),
                dtoMapper.auditInfo(entry.getCreatedAt(), entry.getUpdatedAt()));
    }

    private FinanceDtos.VoucherResponse voucherResponse(FinanceVoucher voucher, List<LedgerEntry> entries) {
        return new FinanceDtos.VoucherResponse(
                voucher.getId(),
                voucher.getVoucherNumber(),
                voucher.getVoucherType(),
                voucher.getVoucherDate(),
                voucher.getReference(),
                voucher.getDescription(),
                voucher.getCategory(),
                voucher.getPaymentMethod(),
                dtoMapper.memberSummary(voucher.getMember()),
                dtoMapper.hierarchySummary(voucher.getChurch()),
                dtoMapper.hierarchySummary(voucher.getBranch()),
                voucherTotal(entries),
                entries.stream().map(this::entryResponse).toList(),
                dtoMapper.auditInfo(voucher.getCreatedAt(), voucher.getUpdatedAt()));
    }

    private FinanceDtos.AutomationRuleResponse automationRuleResponse(FinanceAutomationRule rule) {
        return new FinanceDtos.AutomationRuleResponse(
                rule.getId(),
                rule.getRuleName(),
                rule.getRuleType(),
                rule.getMatchValue(),
                rule.getVoucherType(),
                rule.getDescriptionTemplate(),
                rule.getReferenceTemplate(),
                rule.getPaymentMethod(),
                rule.getFixedAmount(),
                rule.getRecurrenceFrequency(),
                rule.getNextRunDate(),
                rule.isActive(),
                dtoMapper.memberSummary(rule.getMember()),
                dtoMapper.hierarchySummary(rule.getChurch()),
                dtoMapper.hierarchySummary(rule.getBranch()),
                accountResponse(rule.getDebitAccount()),
                accountResponse(rule.getCreditAccount()),
                dtoMapper.auditInfo(rule.getCreatedAt(), rule.getUpdatedAt()));
    }

    private LocalDate nextRunDate(LocalDate currentRunDate, FinanceRecurrenceFrequency frequency) {
        return switch (frequency) {
            case WEEKLY -> currentRunDate.plusWeeks(1);
            case MONTHLY -> currentRunDate.plusMonths(1);
            case QUARTERLY -> currentRunDate.plusMonths(3);
        };
    }

    private String applyTemplate(String template, FinanceAutomationRule rule) {
        if (template == null || template.isBlank()) {
            return rule.getRuleName();
        }
        return template.replace("{date}", rule.getNextRunDate().toString())
                .replace("{ruleName}", rule.getRuleName());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void recordSystemAudit(
            Tenant tenant,
            User actor,
            String action,
            String entityType,
            Long entityId,
            String summary,
            String metadataJson) {
        AuditLog log = new AuditLog();
        log.setTenant(tenant);
        log.setActorUser(actor);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setSummary(summary);
        log.setMetadataJson(metadataJson);
        auditLogRepository.save(log);
    }
}
