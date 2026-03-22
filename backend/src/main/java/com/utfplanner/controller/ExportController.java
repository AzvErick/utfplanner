package com.utfplanner.controller;

import com.utfplanner.dto.ApiDtos;
import com.utfplanner.model.PlanningResult;
import com.utfplanner.service.GoogleCalendarService;
import com.utfplanner.service.IcsExportService;
import com.utfplanner.service.NotionExportService;
import com.utfplanner.service.PdfParsingService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final PdfParsingService pdfService;
    private final IcsExportService icsService;
    private final GoogleCalendarService googleService;
    private final NotionExportService notionService;

    public ExportController(PdfParsingService pdfService, IcsExportService icsService,
                            GoogleCalendarService googleService, NotionExportService notionService) {
        this.pdfService = pdfService;
        this.icsService = icsService;
        this.googleService = googleService;
        this.notionService = notionService;
    }

    // ──────────────────────────────────────────────
    // ICS EXPORT (Apple Calendar / Outlook)
    // ──────────────────────────────────────────────

    @PostMapping("/ics")
    public ResponseEntity<byte[]> exportIcs(@RequestBody ApiDtos.ExportRequest request) {
        PlanningResult planning = pdfService.getById(request.getPlanningId()).orElse(null);
        if (planning == null) {
            return ResponseEntity.notFound().build();
        }

        String ics = icsService.generateIcs(planning, request.getEventIds());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/calendar"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(planning.getDisciplineName().replaceAll("\\s+", "_") + "_calendario.ics",
                        StandardCharsets.UTF_8)
                .build());

        return new ResponseEntity<>(ics.getBytes(StandardCharsets.UTF_8), headers, HttpStatus.OK);
    }

    // ──────────────────────────────────────────────
    // GOOGLE CALENDAR EXPORT
    // ──────────────────────────────────────────────

    @PostMapping("/google-calendar")
    public ResponseEntity<ApiDtos.ExportResponse> exportToGoogle(
            @RequestBody ApiDtos.GoogleExportRequest request) {

        PlanningResult planning = pdfService.getById(request.getPlanningId()).orElse(null);
        if (planning == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            String calendarId = request.getCalendarId() != null ? request.getCalendarId() : "primary";
            int exported = googleService.exportEvents(
                    request.getAccessToken(), calendarId, planning, request.getEventIds());

            return ResponseEntity.ok(ApiDtos.ExportResponse.builder()
                    .success(true)
                    .message(exported + " eventos adicionados ao Google Calendar")
                    .eventsExported(exported)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.ok(ApiDtos.ExportResponse.builder()
                    .success(false)
                    .message("Erro ao exportar: " + e.getMessage())
                    .eventsExported(0)
                    .build());
        }
    }

    // ──────────────────────────────────────────────
    // NOTION EXPORT
    // ──────────────────────────────────────────────

    @PostMapping("/notion")
    public ResponseEntity<ApiDtos.ExportResponse> exportToNotion(
            @RequestBody ApiDtos.NotionExportRequest request) {

        PlanningResult planning = pdfService.getById(request.getPlanningId()).orElse(null);
        if (planning == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            int exported = notionService.exportToDatabase(
                    request.getDatabaseId(), planning, request.getEventIds());

            return ResponseEntity.ok(ApiDtos.ExportResponse.builder()
                    .success(true)
                    .message(exported + " eventos adicionados ao Notion")
                    .eventsExported(exported)
                    .url("https://notion.so/" + request.getDatabaseId().replace("-", ""))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.ok(ApiDtos.ExportResponse.builder()
                    .success(false)
                    .message("Erro ao exportar: " + e.getMessage())
                    .eventsExported(0)
                    .build());
        }
    }
}
