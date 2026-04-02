package com.churchdevinearch.service;

import com.churchdevinearch.dto.DashboardDtos;
import com.churchdevinearch.dto.EventDtos;
import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.dto.ReminderDtos;
import com.churchdevinearch.dto.ScheduleDtos;
import com.churchdevinearch.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final EventRepository eventRepository;
    private final MemberService memberService;
    private final EventService eventService;
    private final ScheduleService scheduleService;
    private final ReminderService reminderService;
    private final FinanceService financeService;

    public DashboardService(
            EventRepository eventRepository,
            MemberService memberService,
            EventService eventService,
            ScheduleService scheduleService,
            ReminderService reminderService,
            FinanceService financeService) {
        this.eventRepository = eventRepository;
        this.memberService = memberService;
        this.eventService = eventService;
        this.scheduleService = scheduleService;
        this.reminderService = reminderService;
        this.financeService = financeService;
    }

    public DashboardDtos.DashboardStatsResponse getStats() {
        FinanceDtos.FinanceSummaryResponse financeSummary = financeService.getOverview().summary();
        return new DashboardDtos.DashboardStatsResponse(
                memberService.getAllMembers().size(),
                financeSummary.collectionTotal(),
                financeSummary.expenseTotal(),
                eventService.getAllEvents().size());
    }

    public DashboardDtos.DashboardOverviewResponse getOverview() {
        DashboardDtos.DashboardStatsResponse stats = getStats();
        List<EventDtos.EventResponse> upcomingEvents = eventService.getUpcomingEvents(4);
        List<ScheduleDtos.ServiceScheduleResponse> schedules = scheduleService.getSchedules();
        List<ReminderDtos.PracticeReminderResponse> reminders = reminderService.getReminders();
        return new DashboardDtos.DashboardOverviewResponse(stats, upcomingEvents, schedules, reminders);
    }
}
