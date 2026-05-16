package com.anjali.insightflowai.enrichment;

import java.util.List;

public record EnrichedCompanyData(
        String domain,
        String summary,
        String industry,
        String location,
        String employeeRange,
        String yearlyRevenueHint,
        int aiReadinessScore,
        List<String> keySignals,
        List<String> auditRecommendations,
        List<String> growthOpportunities
) {
}
