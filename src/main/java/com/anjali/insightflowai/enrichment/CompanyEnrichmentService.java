package com.anjali.insightflowai.enrichment;

import com.anjali.insightflowai.config.AppProperties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CompanyEnrichmentService {
    private final AppProperties appProperties;
    private final WebClient webClient;

    public CompanyEnrichmentService(AppProperties appProperties) {
        this.appProperties = appProperties;
        this.webClient = WebClient.builder().build();
    }

    public EnrichedCompanyData enrich(String companyName, String websiteRaw, String notes) {
        String normalized = normalizeWebsite(websiteRaw);
        String domain = URI.create(normalized).getHost();

        Map<String, Object> clearbit = fetchClearbit(domain);
        String summary = textOrFallback(clearbit.get("description"), scrapeDescription(normalized));
        String industry = textOrFallback(clearbit.get("category"), inferIndustry(summary, companyName));
        String location = textOrFallback(clearbit.get("location"), "Not publicly available");
        String employees = textOrFallback(clearbit.get("employees"), "Unknown");
        String revenueHint = estimateRevenueHint(employees, industry);

        List<String> signals = new ArrayList<>();
        signals.add("Website reviewed: " + normalized);
        signals.add("Domain authority baseline inferred from public website presence");
        if (!"Unknown".equals(employees)) {
            signals.add("Estimated team size signal: " + employees);
        }
        if (!"Not publicly available".equals(location)) {
            signals.add("Primary location signal: " + location);
        }

        List<String> recs = buildRecommendations(industry, summary, notes, companyName);
        List<String> growthOpportunities = buildGrowthOpportunities(industry, summary, notes);
        int readinessScore = calculateAiReadinessScore(summary, notes, employees);

        return new EnrichedCompanyData(
                domain, summary, industry, location, employees, revenueHint, readinessScore, signals, recs, growthOpportunities
        );
    }

    private Map<String, Object> fetchClearbit(String domain) {
        if (appProperties.clearbitApiKey() == null || appProperties.clearbitApiKey().isBlank()) {
            return Map.of();
        }
        try {
            return webClient.get()
                    .uri("https://company.clearbit.com/v2/companies/find?domain=" + domain)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + appProperties.clearbitApiKey())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            return Map.of();
        }
    }

    private String scrapeDescription(String website) {
        try {
            Document doc = Jsoup.connect(website).userAgent("Mozilla/5.0").timeout(7_000).get();
            String meta = doc.select("meta[name=description]").attr("content");
            if (meta != null && !meta.isBlank()) {
                return meta;
            }
            String title = doc.title();
            return (title == null || title.isBlank()) ? "No reliable public description found." : title;
        } catch (Exception e) {
            return "No reliable public description found.";
        }
    }

    private String estimateRevenueHint(String employees, String industry) {
        if (employees.equalsIgnoreCase("Unknown")) {
            return "No dependable public revenue estimate.";
        }
        return "Likely " + industry + " SMB-to-midmarket revenue profile based on team size (" + employees + ").";
    }

    private String inferIndustry(String summary, String companyName) {
        String combined = (summary + " " + companyName).toLowerCase(Locale.ROOT);
        if (combined.contains("fintech") || combined.contains("finance")) return "Finance / FinTech";
        if (combined.contains("consulting")) return "Consulting Services";
        if (combined.contains("saas") || combined.contains("software")) return "SaaS / Software";
        if (combined.contains("health")) return "Healthcare";
        return "General B2B Services";
    }

    private List<String> buildRecommendations(String industry, String summary, String notes, String companyName) {
        String normalizedNotes = notes == null ? "" : notes.toLowerCase(Locale.ROOT);
        List<String> recommendations = new ArrayList<>();

        recommendations.add("Refine homepage hero value proposition to target " + industry +
                " decision-makers with one measurable outcome above the fold.");
        recommendations.add("Add an intent-based CTA sequence for " + companyName +
                ": discovery call, audit request, and proof asset follow-up.");

        if (normalizedNotes.contains("onboarding")) {
            recommendations.add("Shorten onboarding handoff with a 3-step guided checklist and behavior-triggered reminder emails.");
        } else {
            recommendations.add("Introduce lifecycle onboarding emails segmented by role and funnel stage to lift activation.");
        }

        if (normalizedNotes.contains("seo") || normalizedNotes.contains("content")) {
            recommendations.add("Create cluster content around high-intent keywords and tie each article to one conversion CTA.");
        } else {
            recommendations.add("Publish two industry proof pieces per month: one benchmark brief and one customer win narrative.");
        }

        recommendations.add("Use this company narrative in outbound copy for relevance: " + summary);
        return recommendations;
    }

    private List<String> buildGrowthOpportunities(String industry, String summary, String notes) {
        String normalizedNotes = notes == null ? "" : notes.toLowerCase(Locale.ROOT);
        List<String> opportunities = new ArrayList<>();
        opportunities.add("AI lead qualification using scoring rules tailored to " + industry + " intent patterns.");
        opportunities.add("Website CTA experiments with message variants tied to the public narrative: " + summary);
        opportunities.add("Automated follow-up workflows that trigger by page intent, form context, and response latency.");
        if (normalizedNotes.contains("automation") || normalizedNotes.contains("workflow")) {
            opportunities.add("Prioritize CRM-to-email orchestration to remove manual prospect handoffs.");
        } else {
            opportunities.add("Deploy a lightweight conversational assistant for lead routing and meeting qualification.");
        }
        return opportunities;
    }

    private int calculateAiReadinessScore(String summary, String notes, String employees) {
        int score = 58;
        String combined = (summary + " " + (notes == null ? "" : notes)).toLowerCase(Locale.ROOT);
        if (combined.contains("automation")) score += 10;
        if (combined.contains("platform") || combined.contains("saas") || combined.contains("software")) score += 8;
        if (!"Unknown".equalsIgnoreCase(employees)) score += 6;
        if (combined.contains("data") || combined.contains("analytics") || combined.contains("ai")) score += 8;
        return Math.min(score, 92);
    }

    private String textOrFallback(Object primary, String fallback) {
        if (primary == null) return fallback;
        if (primary instanceof Map<?, ?> map && map.containsKey("industry")) {
            Object value = map.get("industry");
            return value == null ? fallback : String.valueOf(value);
        }
        String text = String.valueOf(primary);
        return text.isBlank() ? fallback : text;
    }

    private String normalizeWebsite(String websiteRaw) {
        String value = websiteRaw.trim();
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            value = "https://" + value;
        }
        return value;
    }
}
