package com.bank.eip.infrastructure.integration.search;

import com.bank.eip.domain.announcement.Announcement;
import com.bank.eip.domain.announcement.AnnouncementRepository;
import com.bank.eip.domain.announcement.AnnouncementWorkflowState;
import com.bank.eip.domain.search.SearchResult;
import com.bank.eip.domain.search.SearchSourceAdapter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementSearchAdapter implements SearchSourceAdapter {

    private static final List<String> PRIVILEGED_ROLES = List.of("MANAGER", "ADMIN", "ANNOUNCEMENT_MANAGER");

    private final AnnouncementRepository announcementRepository;

    public AnnouncementSearchAdapter(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    @Override
    public String sourceType() {
        return "ANNOUNCEMENT";
    }

    @Override
    public List<SearchResult> search(String keyword, String employeeId, List<String> roles) {
        boolean isPrivileged = roles.stream().anyMatch(PRIVILEGED_ROLES::contains);
        List<Announcement> candidates = isPrivileged
            ? announcementRepository.findAll()
            : announcementRepository.findByState(AnnouncementWorkflowState.PUBLISHED);

        String lowerKeyword = keyword.toLowerCase();
        List<SearchResult> results = new ArrayList<>();
        for (Announcement a : candidates) {
            boolean matches = (a.title() != null && a.title().toLowerCase().contains(lowerKeyword))
                || (a.summary() != null && a.summary().toLowerCase().contains(lowerKeyword))
                || (a.content() != null && a.content().toLowerCase().contains(lowerKeyword));
            if (!matches) {
                continue;
            }
            boolean isPublished = a.workflowState() == AnnouncementWorkflowState.PUBLISHED;
            String visibility = (isPublished || isPrivileged) ? "VISIBLE" : "RESTRICTED";
            results.add(new SearchResult(
                a.announcementId(),
                "ANNOUNCEMENT",
                "EIP",
                a.title(),
                a.summary(),
                isPublished || isPrivileged ? "/announcements/" + a.announcementId() : null,
                visibility
            ));
        }
        return results;
    }
}
