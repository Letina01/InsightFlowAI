package com.anjali.insightflowai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String reportsDir,
        String clearbitApiKey,
        boolean enableSheetsLogging,
        boolean enableDriveArchiving,
        String googleAccessToken,
        String googleSheetId,
        String googleDriveFolderId
) {
}
