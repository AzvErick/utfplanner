package com.utfplanner.service;

import com.utfplanner.model.AcademicEvent;
import com.utfplanner.model.EventType;
import com.utfplanner.model.PlanningResult;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfParsingService {

    private static final Logger log = LoggerFactory.getLogger(PdfParsingService.class);
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // In-memory store for parsed results (replace with DB for production)
    private final Map<String, PlanningResult> store = new ConcurrentHashMap<>();

    public PlanningResult parsePdf(MultipartFile file) throws IOException {
        String text = extractText(file);
        log.debug("Extracted PDF text ({} chars)", text.length());

        String id = UUID.randomUUID().toString().substring(0, 8);
        String disciplineName = extractDisciplineName(text);
        String code = extractCode(text);
        String professor = extractProfessor(text);
        String semester = extractSemester(text);
        String formula = extractFormula(text);
        List<AcademicEvent> events = extractEvents(text);

        PlanningResult result = PlanningResult.builder()
                .id(id)
                .disciplineName(disciplineName)
                .code(code)
                .professor(professor)
                .semester(semester)
                .formula(formula)
                .events(events)
                .build();

        store.put(id, result);
        log.info("Parsed planning '{}' with {} events (id={})", disciplineName, events.size(), id);
        return result;
    }

    public Optional<PlanningResult> getById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    // ──────────────────────────────────────────────
    // PDF TEXT EXTRACTION
    // ──────────────────────────────────────────────

    private String extractText(MultipartFile file) throws IOException {
        try (PDDocument doc = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(doc);
        }
    }

    // ──────────────────────────────────────────────
    // METADATA EXTRACTION
    // ──────────────────────────────────────────────

    private String extractDisciplineName(String text) {
        // Pattern: "Planejamento de Aula\n<discipline name>\n<code>"
        Pattern[] patterns = {
                Pattern.compile("Planejamento de Aula\\s*\\n\\s*(.+?)\\s*\\n"),
                Pattern.compile("Planejamento de Aula\\s*[-–]?\\s*(.+?)(?:\\s*\\n|$)", Pattern.MULTILINE),
        };
        for (Pattern p : patterns) {
            Matcher m = p.matcher(text);
            if (m.find()) {
                String name = m.group(1).trim();
                if (!name.isEmpty() && !name.matches("[A-Z]{2}\\d{2}.*")) {
                    return name;
                }
            }
        }
        // Fallback: look for known UTFPR discipline patterns
        Matcher m = Pattern.compile("(Lógica[^\\n]*|Algoritmos[^\\n]*|Cálculo[^\\n]*|Programação[^\\n]*)").matcher(text);
        return m.find() ? m.group(1).trim() : "Disciplina UTFPR";
    }

    private String extractCode(String text) {
        Matcher m = Pattern.compile("([A-Z]{2}\\d{2}[A-Z]*-\\d[A-Z]+\\d)").matcher(text);
        return m.find() ? m.group(1) : "";
    }

    private String extractProfessor(String text) {
        Matcher m = Pattern.compile("Professor\\(a\\):\\s*(.+?)\\s*\\n").matcher(text);
        return m.find() ? m.group(1).trim() : "";
    }

    private String extractSemester(String text) {
        Matcher m = Pattern.compile("(\\d+[ºo°]\\s*semestre\\s*de\\s*\\d{4})", Pattern.CASE_INSENSITIVE).matcher(text);
        return m.find() ? m.group(1) : "";
    }

    private String extractFormula(String text) {
        Matcher m = Pattern.compile("MF\\s*=\\s*([^\\n]+)").matcher(text);
        if (m.find()) {
            String formula = m.group(1).trim();
            // Get the most detailed formula if there are multiple
            while (m.find()) {
                String next = m.group(1).trim();
                if (next.length() > formula.length()) formula = next;
            }
            return formula;
        }
        return "";
    }

    // ──────────────────────────────────────────────
    // EVENT EXTRACTION
    // ──────────────────────────────────────────────

    private List<AcademicEvent> extractEvents(String text) {
        Set<String> seenKeys = new HashSet<>();
        List<AcademicEvent> events = new ArrayList<>();

        // 1. Extract formal evaluations from "Avaliações" sections
        //    Pattern: date  weight  description
        Pattern evalPattern = Pattern.compile(
                "(\\d{2}/\\d{2}/\\d{4})\\s+(\\d+)\\s+(Avaliação\\s*\\d*|Trabalho\\s*\\d*|Reavaliação)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher evalMatcher = evalPattern.matcher(text);
        while (evalMatcher.find()) {
            String dateStr = evalMatcher.group(1);
            int peso = Integer.parseInt(evalMatcher.group(2));
            String desc = evalMatcher.group(3).trim();
            EventType type = classifyEvent(desc);

            addEvent(events, seenKeys, dateStr, desc, type, peso);
        }

        // 2. Extract "exercícios Valendo nota" / "Entrega dos exercícios"
        Pattern entregaPattern = Pattern.compile(
                "(\\d{2}/\\d{2}/\\d{4})[\\s\\S]*?(?:exercícios\\s+[Vv]alendo\\s+nota|[Ee]ntrega\\s+dos\\s+exercícios)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher entregaMatcher = entregaPattern.matcher(text);
        while (entregaMatcher.find()) {
            String dateStr = entregaMatcher.group(1);
            addEvent(events, seenKeys, dateStr, "Exercícios valendo nota", EventType.ENTREGA, null);
        }

        // 3. Extract "Reavaliação" from class content
        Pattern reavalPattern = Pattern.compile(
                "(\\d{2}/\\d{2}/\\d{4})[\\s\\S]*?Reavaliação",
                Pattern.CASE_INSENSITIVE
        );
        Matcher reavalMatcher = reavalPattern.matcher(text);
        while (reavalMatcher.find()) {
            String dateStr = reavalMatcher.group(1);
            addEvent(events, seenKeys, dateStr, "Reavaliação", EventType.REAVALIACAO, null);
        }

        // 4. Extract revision classes ("Revisão para")
        Pattern revisaoPattern = Pattern.compile(
                "(\\d{2}/\\d{2}/\\d{4})[\\s\\S]*?Revisão\\s+para\\s+(a\\s+)?(prova|[Aa]valiação)\\s*(\\d*)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher revisaoMatcher = revisaoPattern.matcher(text);
        while (revisaoMatcher.find()) {
            String dateStr = revisaoMatcher.group(1);
            String num = revisaoMatcher.group(4);
            String desc = "Revisão para Avaliação" + (num.isEmpty() ? "" : " " + num);
            addEvent(events, seenKeys, dateStr, desc, EventType.PROVA, null);
        }

        events.sort(Comparator.comparing(AcademicEvent::getDate));
        return events;
    }

    private EventType classifyEvent(String description) {
        String lower = description.toLowerCase();
        if (lower.contains("trabalho")) return EventType.TRABALHO;
        if (lower.contains("reavalia")) return EventType.REAVALIACAO;
        if (lower.contains("entrega") || lower.contains("exercício")) return EventType.ENTREGA;
        return EventType.PROVA;
    }

    private void addEvent(List<AcademicEvent> events, Set<String> seenKeys,
                          String dateStr, String description, EventType type, Integer peso) {
        String key = dateStr + "-" + description.toLowerCase().replaceAll("\\s+", "");
        if (seenKeys.contains(key)) return;
        seenKeys.add(key);

        try {
            LocalDate date = LocalDate.parse(dateStr, BR_DATE);
            String weekday = date.getDayOfWeek()
                    .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("pt-BR"));

            events.add(AcademicEvent.builder()
                    .id(UUID.randomUUID().toString().substring(0, 8))
                    .date(date)
                    .description(description)
                    .type(type)
                    .peso(peso)
                    .weekday(weekday)
                    .build());
        } catch (Exception e) {
            log.warn("Failed to parse date '{}': {}", dateStr, e.getMessage());
        }
    }
}
