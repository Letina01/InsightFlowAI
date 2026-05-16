package com.anjali.insightflowai.integrations;

import com.anjali.insightflowai.config.AppProperties;
import com.anjali.insightflowai.lead.LeadRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class GoogleWorkspaceService {
    private final AppProperties appProperties;
    private final WebClient webClient = WebClient.builder().build();

    public GoogleWorkspaceService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public void appendLead(LeadRequest lead, String status) {
        if (!appProperties.enableSheetsLogging()) return;
        if (appProperties.googleAccessToken() == null || appProperties.googleSheetId() == null) return;

        Map<String, Object> body = Map.of(
                "values", List.of(List.of(
                        lead.name(),
                        lead.email(),
                        lead.companyName(),
                        LocalDateTime.now().toString(),
                        status
                ))
        );

        try {
            webClient.post()
                    .uri("https://sheets.googleapis.com/v4/spreadsheets/" + appProperties.googleSheetId() +
                            "/values/A:E:append?valueInputOption=RAW")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + appProperties.googleAccessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (Exception ignored) {
        }
    }

    public void archivePdf(Path pdfPath) {
        if (!appProperties.enableDriveArchiving()) return;
        if (appProperties.googleAccessToken() == null || appProperties.googleDriveFolderId() == null) return;
        // Lightweight stub; full multipart upload can be added for production.
    }
}
