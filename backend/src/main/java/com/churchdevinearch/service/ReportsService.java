package com.churchdevinearch.service;

import com.churchdevinearch.dto.ReportDtos;
import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.entity.Attendance;
import com.churchdevinearch.repository.AttendanceRepository;
import com.churchdevinearch.repository.MemberRepository;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportsService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;
    private final CurrentRequestService currentRequestService;
    private final HierarchyScopeService hierarchyScopeService;
    private final FinanceService financeService;

    public ReportsService(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository,
            CurrentRequestService currentRequestService,
            HierarchyScopeService hierarchyScopeService,
            FinanceService financeService) {
        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
        this.currentRequestService = currentRequestService;
        this.hierarchyScopeService = hierarchyScopeService;
        this.financeService = financeService;
    }

    public ReportDtos.ReportsOverviewResponse getOverview() {
        Long tenantId = currentRequestService.currentTenantId();
        LocalDate today = LocalDate.now();
        List<com.churchdevinearch.entity.Member> members = hierarchyScopeService.filterMembers(memberRepository.findByTenantId(tenantId));
        FinanceDtos.FinanceOverviewResponse financeOverview = financeService.getOverview();

        List<ReportDtos.AttendanceTrendPoint> attendance = java.util.stream.IntStream.rangeClosed(0, 3)
                .mapToObj(offset -> {
                    LocalDate date = today.minusWeeks(3 - offset);
                    List<Attendance> records = attendanceRepository.findByTenantIdAndDate(tenantId, date).stream()
                            .filter(record -> hierarchyScopeService.canAccessMember(record.getMember())
                                    && hierarchyScopeService.canAccessEvent(record.getEvent()))
                            .toList();
                    long count = records.size();
                    return new ReportDtos.AttendanceTrendPoint("Week " + (offset + 1), count, count, 0);
                })
                .toList();

        Map<String, Long> participationCounts = members.stream()
                .collect(Collectors.groupingBy(member -> member.getChoirName() == null || member.getChoirName().isBlank()
                        ? "Unassigned"
                        : member.getChoirName(), Collectors.counting()));

        List<ReportDtos.ParticipationPoint> participation = participationCounts.entrySet().stream()
                .map(entry -> new ReportDtos.ParticipationPoint(entry.getKey(), entry.getValue()))
                .toList();

        List<ReportDtos.FinanceTrendPoint> finance = financeOverview.monthlyTrend().stream()
                .skip(Math.max(0, financeOverview.monthlyTrend().size() - 4))
                .map(point -> new ReportDtos.FinanceTrendPoint(point.period(), point.collections(), point.expenses()))
                .toList();

        int memberCount = members.size();
        long activeChoirMembers = members.stream()
                .map(com.churchdevinearch.entity.Member::getChoirName)
                .filter(value -> value != null && !value.isBlank())
                .count();
        BigDecimal totalCollections = financeOverview.summary().collectionTotal();
        BigDecimal totalExpenses = financeOverview.summary().expenseTotal();

        List<ReportDtos.ReportInsight> insights = List.of(
                new ReportDtos.ReportInsight("Attendance trend", String.valueOf(attendance.stream().mapToLong(ReportDtos.AttendanceTrendPoint::attendance).sum()), "Recorded attendance entries over the last four weeks."),
                new ReportDtos.ReportInsight("Choir participation", activeChoirMembers + "/" + memberCount, "Members currently assigned to a choir."),
                new ReportDtos.ReportInsight("Finance variance", totalCollections.subtract(totalExpenses).toPlainString(), "Collections minus expenses across the live ledger."),
                new ReportDtos.ReportInsight("Automation readiness", String.valueOf(financeOverview.summary().activeRuleCount()), "Active finance automation rules currently enabled."));

        return new ReportDtos.ReportsOverviewResponse(attendance, participation, finance, insights);
    }
}
