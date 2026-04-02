package com.churchdevinearch.dto;

import java.math.BigDecimal;
import java.util.List;

public final class DashboardDtos {
    private DashboardDtos() {
    }

    public record DashboardStatsResponse(
            long totalMembers,
            BigDecimal totalDonations,
            BigDecimal totalExpenses,
            long totalEvents) {
    }

    public record DashboardOverviewResponse(
            DashboardStatsResponse stats,
            List<EventDtos.EventResponse> upcomingEvents,
            List<ScheduleDtos.ServiceScheduleResponse> schedules,
            List<ReminderDtos.PracticeReminderResponse> reminders) {
    }
}
