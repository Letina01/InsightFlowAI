package com.anjali.insightflowai.report;

import com.anjali.insightflowai.enrichment.EnrichedCompanyData;
import com.anjali.insightflowai.lead.LeadRequest;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ReportPdfService {
    public Path generate(LeadRequest lead, EnrichedCompanyData data, Path reportDir) {
        try {
            Files.createDirectories(reportDir);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeCompany = lead.companyName().replaceAll("[^a-zA-Z0-9-_]", "_");
            Path out = reportDir.resolve(safeCompany + "_audit_" + stamp + ".pdf");

            try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
                Document document = new Document();
                PdfWriter.getInstance(document, fos);
                document.open();
                document.add(new Paragraph("InsightFlowAI - Personalized Company Audit",
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Prepared for: " + lead.name() + " (" + lead.companyName() + ")",
                        FontFactory.getFont(FontFactory.HELVETICA, 12)));
                document.add(new Paragraph("Date: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
                document.add(new Paragraph(" "));

                section(document, "Company Snapshot");
                body(document, "Domain: " + data.domain());
                body(document, "Industry: " + data.industry());
                body(document, "Location: " + data.location());
                body(document, "Estimated Employee Range: " + data.employeeRange());
                body(document, "Revenue Signal: " + data.yearlyRevenueHint());
                body(document, "Summary: " + data.summary());

                section(document, "Observed Public Signals");
                for (String signal : data.keySignals()) {
                    body(document, "- " + signal);
                }

                section(document, "Recommended Next Steps");
                for (String recommendation : data.auditRecommendations()) {
                    body(document, "- " + recommendation);
                }
                document.close();
            }
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate report PDF", e);
        }
    }

    private void section(Document document, String text) throws Exception {
        document.add(new Paragraph(" "));
        document.add(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
    }

    private void body(Document document, String text) throws Exception {
        document.add(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL)));
    }
}
