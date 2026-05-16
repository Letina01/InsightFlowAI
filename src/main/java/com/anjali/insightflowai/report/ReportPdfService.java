package com.anjali.insightflowai.report;

import com.anjali.insightflowai.enrichment.EnrichedCompanyData;
import com.anjali.insightflowai.lead.LeadRequest;
import com.lowagie.text.Chunk;
import com.lowagie.text.Element;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportPdfService {
    public Path generate(LeadRequest lead, EnrichedCompanyData data, Path reportDir) {
        try {
            Files.createDirectories(reportDir);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeCompany = lead.companyName().replaceAll("[^a-zA-Z0-9-_]", "_");
            Path out = reportDir.resolve(safeCompany + "_audit_" + stamp + ".pdf");

            try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
                Document document = new Document(PageSize.A4, 52, 52, 56, 56);
                PdfWriter.getInstance(document, fos);
                document.open();

                title(document, "InsightFlowAI Business Intelligence Audit");
                subtitle(document, "AI-Powered Growth and Automation Assessment");
                body(document, "Prepared for: " + lead.name() + " | " + lead.companyName());
                body(document, "Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                body(document, "Website: " + lead.companyWebsite());

                section(document, "Executive Summary");
                body(document, "This mini-audit evaluates public business signals and identifies high-impact automation and conversion opportunities.");
                body(document, "AI Readiness Score: " + data.aiReadinessScore() + "/100");

                section(document, "Company Overview");
                body(document, "Domain: " + data.domain());
                body(document, "Industry: " + data.industry());
                body(document, "Location: " + data.location());
                body(document, "Estimated Team Size: " + data.employeeRange());
                body(document, "Revenue Profile Signal: " + data.yearlyRevenueHint());
                body(document, "Business Narrative: " + data.summary());

                section(document, "AI-Based Business Insights");
                bulletList(document, data.keySignals());

                section(document, "Website and UX Observations");
                bulletList(document, List.of(
                        "Current web narrative should map faster to one clear commercial outcome.",
                        "Primary CTA should be visible earlier and repeated with context.",
                        "Proof assets (case studies, metrics, testimonials) should support trust at decision points."
                ));

                section(document, "Automation Opportunities");
                bulletList(document, data.growthOpportunities());

                section(document, "Lead Conversion Suggestions");
                bulletList(document, List.of(
                        "Use segmented lead response templates by industry and intent.",
                        "Route high-intent leads to rapid follow-up within 5 minutes.",
                        "Add one qualifying question in forms to personalize first reply."
                ));

                section(document, "Recommended Next Steps");
                bulletList(document, data.auditRecommendations());

                section(document, "Growth Opportunities");
                body(document, "Prioritize the top 2 opportunities from this report, run for 30 days, and measure conversion rate, reply rate, and meeting-booked rate.");

                footer(document, "Confidential - InsightFlowAI Advisory Preview");
                document.close();
            }
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate report PDF", e);
        }
    }

    private void title(Document document, String text) throws Exception {
        Paragraph p = new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20));
        p.setSpacingAfter(4f);
        document.add(p);
    }

    private void subtitle(Document document, String text) throws Exception {
        Paragraph p = new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA, 11));
        p.setSpacingAfter(14f);
        document.add(p);
    }

    private void section(Document document, String text) throws Exception {
        document.add(new Paragraph(" "));
        Paragraph p = new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
        p.setSpacingAfter(6f);
        document.add(p);
    }

    private void body(Document document, String text) throws Exception {
        Paragraph p = new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL));
        p.setSpacingAfter(4f);
        p.setAlignment(Element.ALIGN_JUSTIFIED);
        document.add(p);
    }

    private void bulletList(Document document, List<String> items) throws Exception {
        for (String item : items) {
            Paragraph p = new Paragraph();
            p.setSpacingAfter(3f);
            p.add(new Chunk("• ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
            p.add(new Chunk(item, FontFactory.getFont(FontFactory.HELVETICA, 11)));
            document.add(p);
        }
    }

    private void footer(Document document, String text) throws Exception {
        document.add(new Paragraph(" "));
        Paragraph p = new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA, 9));
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(10f);
        document.add(p);
    }
}
