package com.anjali.insightflowai.lead;

import com.anjali.insightflowai.config.AppProperties;
import com.anjali.insightflowai.enrichment.CompanyEnrichmentService;
import com.anjali.insightflowai.enrichment.EnrichedCompanyData;
import com.anjali.insightflowai.integrations.GoogleWorkspaceService;
import com.anjali.insightflowai.notification.EmailService;
import com.anjali.insightflowai.report.ReportPdfService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
public class LeadWorkflowController {
    private final CompanyEnrichmentService enrichmentService;
    private final ReportPdfService reportPdfService;
    private final EmailService emailService;
    private final GoogleWorkspaceService googleWorkspaceService;
    private final AppProperties appProperties;

    public LeadWorkflowController(
            CompanyEnrichmentService enrichmentService,
            ReportPdfService reportPdfService,
            EmailService emailService,
            GoogleWorkspaceService googleWorkspaceService,
            AppProperties appProperties
    ) {
        this.enrichmentService = enrichmentService;
        this.reportPdfService = reportPdfService;
        this.emailService = emailService;
        this.googleWorkspaceService = googleWorkspaceService;
        this.appProperties = appProperties;
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, String>> submitLead(@Valid @RequestBody LeadRequest lead) {
        try {
            EnrichedCompanyData data = enrichmentService.enrich(lead.companyName(), lead.companyWebsite(), lead.notes());
            Path reportPath = reportPdfService.generate(lead, data, Path.of(appProperties.reportsDir()));
            emailService.sendReport(lead.email(), lead.name(), lead.companyName(), reportPath);
            googleWorkspaceService.appendLead(lead, "SENT");
            googleWorkspaceService.archivePdf(reportPath);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Lead processed and report emailed",
                    "reportPath", reportPath.toString()
            ));
        } catch (Exception e) {
            googleWorkspaceService.appendLead(lead, "FAILED");
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "failed",
                    "message", e.getMessage()
            ));
        }
    }
}
