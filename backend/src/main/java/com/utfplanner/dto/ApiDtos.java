package com.utfplanner.dto;

import com.utfplanner.model.AcademicEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class ApiDtos {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParseResponse {
        private String id;
        private String disciplineName;
        private String code;
        private String professor;
        private String semester;
        private String formula;
        private List<AcademicEvent> events;
        private int totalEvents;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExportRequest {
        private String planningId;
        private List<String> eventIds; // null = all events
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GoogleExportRequest {
        private String accessToken;
        private String calendarId; // "primary" by default
        private String planningId;
        private List<String> eventIds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotionExportRequest {
        private String planningId;
        private String databaseId; // Notion database to add pages to
        private List<String> eventIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExportResponse {
        private boolean success;
        private String message;
        private int eventsExported;
        private String url; // redirect or resource URL
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthUrlResponse {
        private String authUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorResponse {
        private int status;
        private String message;
        private String timestamp;
    }
}
