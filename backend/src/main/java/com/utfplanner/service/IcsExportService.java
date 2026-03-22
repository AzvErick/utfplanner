package com.utfplanner.service;

import com.utfplanner.model.AcademicEvent;
import com.utfplanner.model.PlanningResult;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class IcsExportService {

    private static final DateTimeFormatter ICS_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    public String generateIcs(PlanningResult planning, List<String> eventIds) {
        List<AcademicEvent> events = filterEvents(planning, eventIds);

        StringBuilder ics = new StringBuilder();
        ics.append("BEGIN:VCALENDAR\r\n");
        ics.append("VERSION:2.0\r\n");
        ics.append("PRODID:-//UTFPlanner//PT-BR\r\n");
        ics.append("CALSCALE:GREGORIAN\r\n");
        ics.append("METHOD:PUBLISH\r\n");
        ics.append("X-WR-CALNAME:").append(planning.getDisciplineName()).append("\r\n");
        ics.append("X-WR-TIMEZONE:America/Sao_Paulo\r\n");

        for (AcademicEvent event : events) {
            ics.append("BEGIN:VEVENT\r\n");
            ics.append("UID:").append(UUID.randomUUID()).append("@utfplanner\r\n");
            ics.append("DTSTART;VALUE=DATE:").append(event.getDate().format(ICS_DATE)).append("\r\n");
            ics.append("DTEND;VALUE=DATE:").append(event.getDate().plusDays(1).format(ICS_DATE)).append("\r\n");
            ics.append("SUMMARY:").append(escapeIcs(event.getDescription()))
                    .append(" - ").append(escapeIcs(planning.getDisciplineName())).append("\r\n");

            StringBuilder desc = new StringBuilder();
            desc.append("Disciplina: ").append(planning.getDisciplineName());
            if (planning.getCode() != null && !planning.getCode().isEmpty()) {
                desc.append("\\nCódigo: ").append(planning.getCode());
            }
            if (event.getPeso() != null) {
                desc.append("\\nPeso: ").append(event.getPeso());
            }
            desc.append("\\nTipo: ").append(event.getType().getLabel());
            ics.append("DESCRIPTION:").append(desc).append("\r\n");

            ics.append("STATUS:CONFIRMED\r\n");

            // Color category based on type
            ics.append("CATEGORIES:").append(event.getType().getLabel()).append("\r\n");

            // Reminder 1 day before
            ics.append("BEGIN:VALARM\r\n");
            ics.append("TRIGGER:-P1D\r\n");
            ics.append("ACTION:DISPLAY\r\n");
            ics.append("DESCRIPTION:").append(event.getDescription())
                    .append(" amanhã!").append("\r\n");
            ics.append("END:VALARM\r\n");

            // Reminder 3 days before
            ics.append("BEGIN:VALARM\r\n");
            ics.append("TRIGGER:-P3D\r\n");
            ics.append("ACTION:DISPLAY\r\n");
            ics.append("DESCRIPTION:").append(event.getDescription())
                    .append(" em 3 dias").append("\r\n");
            ics.append("END:VALARM\r\n");

            ics.append("END:VEVENT\r\n");
        }

        ics.append("END:VCALENDAR\r\n");
        return ics.toString();
    }

    private List<AcademicEvent> filterEvents(PlanningResult planning, List<String> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) {
            return planning.getEvents();
        }
        return planning.getEvents().stream()
                .filter(e -> eventIds.contains(e.getId()))
                .toList();
    }

    private String escapeIcs(String text) {
        return text.replace("\\", "\\\\")
                .replace(",", "\\,")
                .replace(";", "\\;")
                .replace("\n", "\\n");
    }
}
