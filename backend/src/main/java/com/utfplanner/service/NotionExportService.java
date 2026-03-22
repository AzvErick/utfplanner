package com.utfplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.utfplanner.config.NotionConfig;
import com.utfplanner.model.AcademicEvent;
import com.utfplanner.model.EventType;
import com.utfplanner.model.PlanningResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotionExportService {

    private static final Logger log = LoggerFactory.getLogger(NotionExportService.class);
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotionConfig config;
    private final RestClient restClient;
    private final ObjectMapper mapper;

    public NotionExportService(NotionConfig config, ObjectMapper mapper) {
        this.config = config;
        this.mapper = mapper;
        this.restClient = RestClient.builder()
                .baseUrl(config.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + config.getApiKey())
                .defaultHeader("Notion-Version", config.getApiVersion())
                .build();
    }

    /**
     * Export events as pages in a Notion database.
     * Database should have: Name (title), Date, Type (select), Weight (number), Discipline (rich_text).
     */
    public int exportToDatabase(String databaseId, PlanningResult planning,
                                List<String> eventIds) {
        List<AcademicEvent> events = filterEvents(planning, eventIds);
        int exported = 0;

        for (AcademicEvent event : events) {
            try {
                createDatabasePage(databaseId, event, planning);
                exported++;
                log.debug("Created Notion page for: {}", event.getDescription());
            } catch (Exception e) {
                log.error("Failed to create Notion page for '{}': {}", event.getDescription(), e.getMessage());
            }
        }
        return exported;
    }

    /**
     * Create a standalone Notion page with a formatted summary table.
     */
    public String createSummaryPage(String parentPageId, PlanningResult planning) throws Exception {
        ObjectNode body = mapper.createObjectNode();

        // Parent
        body.putObject("parent").put("page_id", parentPageId);

        // Title
        ObjectNode props = body.putObject("properties");
        ArrayNode titleArr = props.putObject("title").putArray("title");
        titleArr.addObject().put("type", "text")
                .putObject("text").put("content", planning.getDisciplineName() + " - Cronograma");

        // Children blocks
        ArrayNode children = body.putArray("children");

        addHeading(children, planning.getDisciplineName(), 1);
        addParagraph(children, String.format("📚 %s | 👩‍🏫 %s | 📆 %s",
                planning.getCode(), planning.getProfessor(), planning.getSemester()));

        if (planning.getFormula() != null && !planning.getFormula().isEmpty()) {
            addCallout(children, "🧮", "Fórmula da Média: MF = " + planning.getFormula());
        }

        addDivider(children);
        addHeading(children, "📅 Datas Importantes", 2);

        // Table
        ObjectNode table = children.addObject();
        table.put("type", "table");
        ObjectNode tableObj = table.putObject("table");
        tableObj.put("table_width", 4);
        tableObj.put("has_column_header", true);
        tableObj.put("has_row_header", false);

        ArrayNode rows = tableObj.putArray("children");
        addTableRow(rows, new String[]{"Data", "Tipo", "Descrição", "Peso"}, true);

        for (AcademicEvent event : planning.getEvents()) {
            addTableRow(rows, new String[]{
                    event.getDate().format(BR_DATE) + " (" + event.getWeekday() + ")",
                    event.getType().getLabel(),
                    event.getDescription(),
                    event.getPeso() != null ? String.valueOf(event.getPeso()) : "-"
            }, false);
        }

        String responseBody = restClient.post()
                .uri("/pages")
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapper.writeValueAsString(body))
                .retrieve()
                .body(String.class);

        JsonNode result = mapper.readTree(responseBody);
        return result.get("url").asText();
    }

    // ──────────────────────────────────────────────

    private void createDatabasePage(String databaseId, AcademicEvent event,
                                    PlanningResult planning) throws Exception {
        ObjectNode body = mapper.createObjectNode();
        body.putObject("parent").put("database_id", databaseId);

        ObjectNode props = body.putObject("properties");

        // Name (title)
        props.putObject("Name").putArray("title").addObject()
                .put("type", "text")
                .putObject("text").put("content", event.getDescription());

        // Date
        props.putObject("Date").putObject("date")
                .put("start", event.getDate().format(ISO_DATE));

        // Type (select)
        ObjectNode sel = props.putObject("Type").putObject("select");
        sel.put("name", event.getType().getLabel());
        sel.put("color", notionColor(event.getType()));

        // Weight
        if (event.getPeso() != null) {
            props.putObject("Weight").put("number", event.getPeso());
        }

        // Discipline
        props.putObject("Discipline").putArray("rich_text").addObject()
                .put("type", "text")
                .putObject("text").put("content", planning.getDisciplineName());

        restClient.post()
                .uri("/pages")
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapper.writeValueAsString(body))
                .retrieve()
                .body(String.class);
    }

    private String notionColor(EventType type) {
        return switch (type) {
            case PROVA -> "red";
            case TRABALHO -> "yellow";
            case ENTREGA -> "green";
            case REAVALIACAO -> "blue";
        };
    }

    // ── Block helpers ───────────────────────────

    private void addHeading(ArrayNode children, String text, int level) {
        String type = "heading_" + level;
        ObjectNode block = children.addObject();
        block.put("type", type);
        block.putObject(type).putArray("rich_text").addObject()
                .put("type", "text")
                .putObject("text").put("content", text);
    }

    private void addParagraph(ArrayNode children, String text) {
        ObjectNode block = children.addObject();
        block.put("type", "paragraph");
        block.putObject("paragraph").putArray("rich_text").addObject()
                .put("type", "text")
                .putObject("text").put("content", text);
    }

    private void addCallout(ArrayNode children, String emoji, String text) {
        ObjectNode block = children.addObject();
        block.put("type", "callout");
        ObjectNode callout = block.putObject("callout");
        callout.putObject("icon").put("type", "emoji").put("emoji", emoji);
        callout.putArray("rich_text").addObject()
                .put("type", "text")
                .putObject("text").put("content", text);
    }

    private void addDivider(ArrayNode children) {
        children.addObject().put("type", "divider").putObject("divider");
    }

    private void addTableRow(ArrayNode rows, String[] cells, boolean header) {
        ObjectNode row = rows.addObject();
        row.put("type", "table_row");
        ArrayNode cellsArr = row.putObject("table_row").putArray("cells");

        for (String cell : cells) {
            ObjectNode textObj = cellsArr.addArray().addObject();
            textObj.put("type", "text");
            textObj.putObject("text").put("content", cell);
            if (header) {
                textObj.putObject("annotations").put("bold", true);
            }
        }
    }

    private List<AcademicEvent> filterEvents(PlanningResult planning, List<String> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) return planning.getEvents();
        return planning.getEvents().stream()
                .filter(e -> eventIds.contains(e.getId()))
                .toList();
    }
}
