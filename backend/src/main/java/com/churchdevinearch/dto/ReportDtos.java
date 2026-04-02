package com.churchdevinearch.dto;

import java.math.BigDecimal;
import java.util.List;

public final class ReportDtos {
    private ReportDtos() {
    }

    public record AttendanceTrendPoint(String period, long attendance, long choir, long visitors) {
    }

    public record ParticipationPoint(String ministry, long value) {
    }

    public record FinanceTrendPoint(String period, BigDecimal collections, BigDecimal expenses) {
    }

    public record ReportInsight(String title, String value, String detail) {
    }

    public record ReportsOverviewResponse(
            List<AttendanceTrendPoint> attendance,
            List<ParticipationPoint> participation,
            List<FinanceTrendPoint> finance,
            List<ReportInsight> insights) {
    }
}
