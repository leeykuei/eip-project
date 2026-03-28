package com.bank.eip.api.announcement;

import java.util.List;

public record AnnouncementListResponse(List<AnnouncementSummaryResponse> items) {
}
