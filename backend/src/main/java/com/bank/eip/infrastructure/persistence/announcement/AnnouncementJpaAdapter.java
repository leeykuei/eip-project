package com.bank.eip.infrastructure.persistence.announcement;

import com.bank.eip.domain.announcement.Announcement;
import com.bank.eip.domain.announcement.AnnouncementRepository;
import com.bank.eip.domain.announcement.AnnouncementWorkflowEvent;
import com.bank.eip.domain.announcement.AnnouncementWorkflowState;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementJpaAdapter implements AnnouncementRepository {

    private final AnnouncementJpaRepository announcementJpaRepository;
    private final AnnouncementWorkflowEventJpaRepository eventJpaRepository;

    public AnnouncementJpaAdapter(
        AnnouncementJpaRepository announcementJpaRepository,
        AnnouncementWorkflowEventJpaRepository eventJpaRepository
    ) {
        this.announcementJpaRepository = announcementJpaRepository;
        this.eventJpaRepository = eventJpaRepository;
    }

    @Override
    public Announcement save(Announcement announcement) {
        AnnouncementEntity entity = toEntity(announcement);
        entity = announcementJpaRepository.save(entity);
        return toDomain(entity);
    }

    @Override
    public Optional<Announcement> findById(String announcementId) {
        return announcementJpaRepository.findById(announcementId).map(this::toDomain);
    }

    @Override
    public List<Announcement> findAll() {
        return announcementJpaRepository.findAll().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Announcement> findByState(AnnouncementWorkflowState state) {
        return announcementJpaRepository.findByWorkflowState(state.name()).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void saveWorkflowEvent(AnnouncementWorkflowEvent event) {
        AnnouncementWorkflowEventEntity entity = new AnnouncementWorkflowEventEntity();
        entity.setAnnouncementId(event.announcementId());
        entity.setFromState(event.fromState().name());
        entity.setToState(event.toState().name());
        entity.setActedBy(event.actedBy());
        entity.setActedAt(event.actedAt());
        entity.setComment(event.comment());
        eventJpaRepository.save(entity);
    }

    private AnnouncementEntity toEntity(Announcement a) {
        AnnouncementEntity e = new AnnouncementEntity();
        e.setAnnouncementId(a.announcementId());
        e.setTitle(a.title());
        e.setSummary(a.summary());
        e.setContent(a.content());
        e.setTargetAudience(a.targetAudience());
        e.setEffectiveFrom(a.effectiveFrom());
        e.setEffectiveTo(a.effectiveTo());
        e.setWorkflowState(a.workflowState().name());
        e.setCreatedBy(a.createdBy());
        e.setUpdatedBy(a.updatedBy());
        e.setCreatedAt(a.createdAt());
        e.setUpdatedAt(a.updatedAt());
        return e;
    }

    private Announcement toDomain(AnnouncementEntity e) {
        return new Announcement(
            e.getAnnouncementId(),
            e.getTitle(),
            e.getSummary(),
            e.getContent(),
            e.getTargetAudience(),
            e.getEffectiveFrom(),
            e.getEffectiveTo(),
            AnnouncementWorkflowState.valueOf(e.getWorkflowState()),
            e.getCreatedBy(),
            e.getUpdatedBy(),
            e.getCreatedAt(),
            e.getUpdatedAt()
        );
    }
}
