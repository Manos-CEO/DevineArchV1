package com.churchdevinearch.service.support;

import com.churchdevinearch.dto.AssetDtos;
import com.churchdevinearch.dto.AttendanceDtos;
import com.churchdevinearch.dto.CommonDtos;
import com.churchdevinearch.dto.DonationDtos;
import com.churchdevinearch.dto.EventDtos;
import com.churchdevinearch.dto.ExpenseDtos;
import com.churchdevinearch.dto.FamilyDtos;
import com.churchdevinearch.dto.HierarchyDtos;
import com.churchdevinearch.dto.LibraryDtos;
import com.churchdevinearch.dto.MemberDtos;
import com.churchdevinearch.dto.NotificationDtos;
import com.churchdevinearch.dto.PhotoDtos;
import com.churchdevinearch.dto.ReminderDtos;
import com.churchdevinearch.dto.ScheduleDtos;
import com.churchdevinearch.entity.Asset;
import com.churchdevinearch.entity.AssetMaintenanceLog;
import com.churchdevinearch.entity.Attendance;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Diocese;
import com.churchdevinearch.entity.Donation;
import com.churchdevinearch.entity.Event;
import com.churchdevinearch.entity.Expense;
import com.churchdevinearch.entity.Family;
import com.churchdevinearch.entity.LibrarySong;
import com.churchdevinearch.entity.Member;
import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.PhotoItem;
import com.churchdevinearch.entity.PracticeReminder;
import com.churchdevinearch.entity.ServiceSchedule;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoMapper {

    public CommonDtos.AuditInfo auditInfo(java.time.LocalDateTime createdAt, java.time.LocalDateTime updatedAt) {
        return new CommonDtos.AuditInfo(createdAt, updatedAt);
    }

    public CommonDtos.HierarchySummary hierarchySummary(Diocese diocese) {
        return diocese == null ? null : new CommonDtos.HierarchySummary(diocese.getId(), diocese.getName(), diocese.getCode());
    }

    public CommonDtos.HierarchySummary hierarchySummary(Church church) {
        return church == null ? null : new CommonDtos.HierarchySummary(church.getId(), church.getName(), church.getCode());
    }

    public CommonDtos.HierarchySummary hierarchySummary(Branch branch) {
        return branch == null ? null : new CommonDtos.HierarchySummary(branch.getId(), branch.getName(), branch.getCode());
    }

    public CommonDtos.FamilySummary familySummary(Family family) {
        return family == null ? null : new CommonDtos.FamilySummary(family.getId(), family.getName());
    }

    public CommonDtos.MemberSummary memberSummary(Member member) {
        return member == null ? null : new CommonDtos.MemberSummary(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getChoirName());
    }

    public FamilyDtos.FamilyResponse familyResponse(Family family) {
        return new FamilyDtos.FamilyResponse(
                family.getId(),
                family.getName(),
                auditInfo(family.getCreatedAt(), family.getUpdatedAt()));
    }

    public MemberDtos.MemberResponse memberResponse(Member member) {
        return new MemberDtos.MemberResponse(
                member.getId(),
                member.getName(),
                member.getPhone(),
                member.getEmail(),
                member.getAge(),
                member.getGender(),
                member.getOccupation(),
                member.getChoirName(),
                member.getMemberStatus(),
                member.getMemberRole(),
                member.getAddress(),
                familySummary(member.getFamily()),
                hierarchySummary(member.getChurch()),
                hierarchySummary(member.getBranch()),
                auditInfo(member.getCreatedAt(), member.getUpdatedAt()));
    }

    public EventDtos.EventResponse eventResponse(Event event) {
        return new EventDtos.EventResponse(
                event.getId(),
                event.getTitle(),
                event.getType(),
                event.getLocation(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                hierarchySummary(event.getChurch()),
                hierarchySummary(event.getBranch()),
                event.getVolunteers().stream().map(this::memberSummary).toList(),
                auditInfo(event.getCreatedAt(), event.getUpdatedAt()));
    }

    public AttendanceDtos.AttendanceResponse attendanceResponse(Attendance attendance) {
        return new AttendanceDtos.AttendanceResponse(
                attendance.getId(),
                attendance.getDate(),
                attendance.getStatus(),
                memberSummary(attendance.getMember()),
                eventResponse(attendance.getEvent()),
                auditInfo(attendance.getCreatedAt(), attendance.getUpdatedAt()));
    }

    public DonationDtos.DonationResponse donationResponse(Donation donation) {
        return new DonationDtos.DonationResponse(
                donation.getId(),
                memberSummary(donation.getMember()),
                donation.getAmount(),
                donation.getType(),
                donation.getPaymentMode(),
                donation.getDate(),
                auditInfo(donation.getCreatedAt(), donation.getUpdatedAt()));
    }

    public ExpenseDtos.ExpenseResponse expenseResponse(Expense expense) {
        return new ExpenseDtos.ExpenseResponse(
                expense.getId(),
                expense.getCategory(),
                expense.getAmount(),
                expense.getDescription(),
                expense.getBillPath(),
                expense.getDate(),
                auditInfo(expense.getCreatedAt(), expense.getUpdatedAt()));
    }

    public AssetDtos.AssetResponse assetResponse(Asset asset) {
        return new AssetDtos.AssetResponse(
                asset.getId(),
                asset.getName(),
                asset.getCategory(),
                asset.getConditionStatus(),
                asset.getPurchaseDate(),
                auditInfo(asset.getCreatedAt(), asset.getUpdatedAt()));
    }

    public AssetDtos.AssetMaintenanceLogResponse assetMaintenanceLogResponse(AssetMaintenanceLog log) {
        return new AssetDtos.AssetMaintenanceLogResponse(
                log.getId(),
                log.getAsset().getId(),
                log.getDescription(),
                log.getDate(),
                log.getCost(),
                auditInfo(log.getCreatedAt(), log.getUpdatedAt()));
    }

    public NotificationDtos.NotificationResponse notificationResponse(Notification notification) {
        return new NotificationDtos.NotificationResponse(
                notification.getId(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getRetryCount(),
                notification.getNextAttemptAt(),
                notification.getLastError(),
                notification.getProviderMessageId(),
                notification.getSentAt(),
                auditInfo(notification.getCreatedAt(), notification.getUpdatedAt()));
    }

    public HierarchyDtos.DioceseResponse dioceseResponse(Diocese diocese) {
        return new HierarchyDtos.DioceseResponse(
                diocese.getId(),
                diocese.getName(),
                diocese.getCode(),
                diocese.getCreatedAt(),
                diocese.getUpdatedAt());
    }

    public HierarchyDtos.ChurchResponse churchResponse(Church church) {
        return new HierarchyDtos.ChurchResponse(
                church.getId(),
                church.getName(),
                church.getCode(),
                church.isMotherChurch(),
                hierarchySummary(church.getDiocese()),
                church.getCreatedAt(),
                church.getUpdatedAt());
    }

    public HierarchyDtos.BranchResponse branchResponse(Branch branch) {
        return new HierarchyDtos.BranchResponse(
                branch.getId(),
                branch.getName(),
                branch.getCode(),
                hierarchySummary(branch.getChurch()),
                branch.getCreatedAt(),
                branch.getUpdatedAt());
    }

    public LibraryDtos.LibrarySongResponse librarySongResponse(LibrarySong song) {
        return new LibraryDtos.LibrarySongResponse(
                song.getId(),
                song.getNumber(),
                song.getTitle(),
                song.getSource(),
                song.getMusicalKey(),
                song.getTempo(),
                song.getMeter(),
                song.getTags(),
                song.getLyrics(),
                song.getAudioUrl(),
                auditInfo(song.getCreatedAt(), song.getUpdatedAt()));
    }

    public CommonDtos.LibrarySongSummary librarySongSummary(LibrarySong song) {
        return new CommonDtos.LibrarySongSummary(song.getId(), song.getNumber(), song.getTitle(), song.getSource(), song.getMusicalKey());
    }

    public ReminderDtos.PracticeReminderResponse practiceReminderResponse(PracticeReminder reminder) {
        return new ReminderDtos.PracticeReminderResponse(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getGroupName(),
                reminder.getScheduleLabel(),
                reminder.getMessage(),
                reminder.getChannel(),
                reminder.isEnabled(),
                auditInfo(reminder.getCreatedAt(), reminder.getUpdatedAt()));
    }

    public PhotoDtos.PhotoItemResponse photoItemResponse(PhotoItem photoItem) {
        return new PhotoDtos.PhotoItemResponse(
                photoItem.getId(),
                photoItem.getTitle(),
                photoItem.getCaption(),
                photoItem.getTone(),
                photoItem.getImageUrl(),
                auditInfo(photoItem.getCreatedAt(), photoItem.getUpdatedAt()));
    }

    public ScheduleDtos.ServiceScheduleResponse scheduleResponse(ServiceSchedule schedule, List<LibrarySong> songs) {
        return new ScheduleDtos.ServiceScheduleResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getNote(),
                schedule.getServiceTime(),
                songs.stream().map(this::librarySongSummary).toList(),
                auditInfo(schedule.getCreatedAt(), schedule.getUpdatedAt()));
    }
}
