package com.bank.eip.application.announcement;

import com.bank.eip.application.audit.AuditLogService;
import com.bank.eip.domain.announcement.Announcement;
import com.bank.eip.domain.announcement.AnnouncementRepository;
import com.bank.eip.domain.announcement.AnnouncementWorkflowEvent;
import com.bank.eip.domain.announcement.AnnouncementWorkflowState;
import com.bank.eip.domain.audit.AuditEvent;
import com.bank.eip.domain.audit.AuditEventType;
import com.bank.eip.domain.audit.AuditResult;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementService {

    private static final List<String> MANAGER_ROLES = List.of("MANAGER", "ADMIN");
    private static final List<String> MANAGER_ANNOUNCEMENT_ROLES = List.of("MANAGER", "ADMIN", "ANNOUNCEMENT_MANAGER");

    private final AnnouncementRepository announcementRepository;
    private final AuditLogService auditLogService;

    public AnnouncementService(AnnouncementRepository announcementRepository, AuditLogService auditLogService) {
        this.announcementRepository = announcementRepository;
        this.auditLogService = auditLogService;
    }

    public Announcement createDraft(
        String employeeId,
        String sessionId,
        String title,
        String summary,
        String content,
        String targetAudience,
        OffsetDateTime effectiveFrom,
        OffsetDateTime effectiveTo
    ) {
        if (effectiveTo != null && effectiveFrom != null && !effectiveTo.isAfter(effectiveFrom)) {
            throw new AnnouncementWorkflowException("effectiveTo must be after effectiveFrom");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Announcement announcement = new Announcement(
            UUID.randomUUID().toString(),
            title,
            summary,
            content,
            targetAudience,
            effectiveFrom,
            effectiveTo,
            AnnouncementWorkflowState.DRAFT,
            employeeId,
            employeeId,
            now,
            now
        );
        Announcement saved = announcementRepository.save(announcement);
        auditLogService.log(new AuditEvent(
            AuditEventType.ANNOUNCEMENT_STATE_CHANGE,
            employeeId,
            sessionId,
            "announcement",
            saved.announcementId(),
            AuditResult.SUCCESS,
            now,
            "{\"toState\":\"DRAFT\",\"action\":\"CREATE\"}"
        ));
        return saved;
    }

    public Announcement submitForReview(String employeeId, String sessionId, String announcementId) {
        return transition(
            employeeId,
            sessionId,
            announcementId,
            AnnouncementWorkflowState.DRAFT,
            AnnouncementWorkflowState.UNDER_REVIEW,
            null
        );
    }

    public Announcement approve(String employeeId, String sessionId, String announcementId) {
        return transition(
            employeeId,
            sessionId,
            announcementId,
            AnnouncementWorkflowState.UNDER_REVIEW,
            AnnouncementWorkflowState.APPROVED,
            null
        );
    }

    public Announcement publish(String employeeId, String sessionId, String announcementId) {
        return transition(
            employeeId,
            sessionId,
            announcementId,
            AnnouncementWorkflowState.APPROVED,
            AnnouncementWorkflowState.PUBLISHED,
            null
        );
    }

    public Announcement withdraw(String employeeId, String sessionId, String announcementId) {
        return transition(
            employeeId,
            sessionId,
            announcementId,
            AnnouncementWorkflowState.PUBLISHED,
            AnnouncementWorkflowState.WITHDRAWN,
            null
        );
    }

    public List<Announcement> getAnnouncements(String employeeId, String sessionId, List<String> roles, String stateFilter) {
        List<Announcement> result;
        boolean isPrivileged = roles.stream().anyMatch(MANAGER_ANNOUNCEMENT_ROLES::contains);

        if (stateFilter != null && !stateFilter.isBlank()) {
            AnnouncementWorkflowState state;
            try {
                state = AnnouncementWorkflowState.valueOf(stateFilter.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new AnnouncementWorkflowException("Invalid state: " + stateFilter);
            }
            if (state != AnnouncementWorkflowState.PUBLISHED && !isPrivileged) {
                result = List.of();
            } else {
                result = announcementRepository.findByState(state);
            }
        } else {
            if (isPrivileged) {
                result = announcementRepository.findAll();
            } else {
                result = announcementRepository.findByState(AnnouncementWorkflowState.PUBLISHED);
            }
        }

        auditLogService.log(new AuditEvent(
            AuditEventType.ANNOUNCEMENT_ACCESS,
            employeeId,
            sessionId,
            "announcement",
            null,
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            null
        ));
        return result;
    }

    public Announcement getById(String announcementId, String employeeId, String sessionId, List<String> roles) {
        Announcement announcement = announcementRepository.findById(announcementId)
            .orElseThrow(() -> new AnnouncementWorkflowException("Announcement not found: " + announcementId));

        boolean isPrivileged = roles.stream().anyMatch(MANAGER_ANNOUNCEMENT_ROLES::contains);
        if (announcement.workflowState() != AnnouncementWorkflowState.PUBLISHED && !isPrivileged) {
            throw new AnnouncementWorkflowException("Access denied to announcement: " + announcementId);
        }

        auditLogService.log(new AuditEvent(
            AuditEventType.ANNOUNCEMENT_ACCESS,
            employeeId,
            sessionId,
            "announcement",
            announcementId,
            AuditResult.SUCCESS,
            OffsetDateTime.now(),
            null
        ));
        return announcement;
    }

    private Announcement transition(
        String employeeId,
        String sessionId,
        String announcementId,
        AnnouncementWorkflowState expectedFrom,
        AnnouncementWorkflowState targetState,
        String comment
    ) {
        Announcement announcement = announcementRepository.findById(announcementId)
            .orElseThrow(() -> new AnnouncementWorkflowException("Announcement not found: " + announcementId));

        if (announcement.workflowState() != expectedFrom) {
            throw new AnnouncementWorkflowException(
                "Invalid state transition: expected " + expectedFrom + " but was " + announcement.workflowState()
            );
        }

        OffsetDateTime now = OffsetDateTime.now();
        Announcement updated = new Announcement(
            announcement.announcementId(),
            announcement.title(),
            announcement.summary(),
            announcement.content(),
            announcement.targetAudience(),
            announcement.effectiveFrom(),
            announcement.effectiveTo(),
            targetState,
            announcement.createdBy(),
            employeeId,
            announcement.createdAt(),
            now
        );
        Announcement saved = announcementRepository.save(updated);

        announcementRepository.saveWorkflowEvent(new AnnouncementWorkflowEvent(
            null,
            announcementId,
            expectedFrom,
            targetState,
            employeeId,
            now,
            comment
        ));

        auditLogService.log(new AuditEvent(
            AuditEventType.ANNOUNCEMENT_STATE_CHANGE,
            employeeId,
            sessionId,
            "announcement",
            announcementId,
            AuditResult.SUCCESS,
            now,
            "{\"fromState\":\"" + expectedFrom + "\",\"toState\":\"" + targetState + "\"}"
        ));
        return saved;
    }
}
