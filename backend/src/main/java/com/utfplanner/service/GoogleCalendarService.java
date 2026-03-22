package com.utfplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utfplanner.config.GoogleCalendarConfig;
import com.utfplanner.model.AcademicEvent;
import com.utfplanner.model.PlanningResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String CALENDAR_API = "https://www.googleapis.com/calendar/v3";
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final GoogleCalendarConfig config;
    private final RestClient restClient;
    private final ObjectMapper mapper;
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    public GoogleCalendarService(GoogleCalendarConfig config, ObjectMapper mapper) {
        this.config = config;
        this.restClient = RestClient.create();
        this.mapper = mapper;
    }

    public String getAuthorizationUrl(String state) {
        return "https://accounts.google.com/o/oauth2/v2/auth?" +
                "client_id=" + config.getClientId() +
                "&redirect_uri=" + config.getRedirectUri() +
                "&response_type=code" +
                "&scope=" + config.getScopes() +
                "&access_type=offline" +
                "&prompt=consent" +
                "&state=" + state;
    }

    public String exchangeCodeForToken(String code) throws Exception {
        var formData = new LinkedMultiValueMap<String, String>();
        formData.add("code", code);
        formData.add("client_id", config.getClientId());
        formData.add("client_secret", config.getClientSecret());
        formData.add("redirect_uri", config.getRedirectUri());
        formData.add("grant_type", "authorization_code");

        String body = restClient.post()
                .uri(TOKEN_URL)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formData)
                .retrieve()
                .body(String.class);

        JsonNode json = mapper.readTree(body);
        if (json.has("error")) {
            throw new RuntimeException("Token exchange failed: " + json.get("error_description").asText());
        }
        return json.get("access_token").asText();
    }

    public void storeToken(String state, String token) {
        tokenStore.put(state, token);
    }

    public String getToken(String state) {
        return tokenStore.get(state);
    }

    public int exportEvents(String accessToken, String calendarId,
                            PlanningResult planning, List<String> eventIds) {
        List<AcademicEvent> events = filterEvents(planning, eventIds);
        int exported = 0;

        for (AcademicEvent event : events) {
            try {
                createCalendarEvent(accessToken, calendarId, event, planning.getDisciplineName());
                exported++;
            } catch (Exception e) {
                log.error("Failed to create event '{}': {}", event.getDescription(), e.getMessage());
            }
        }
        return exported;
    }

    private void createCalendarEvent(String accessToken, String calendarId,
                                     AcademicEvent event, String disciplineName) throws Exception {
        String colorId = switch (event.getType()) {
            case PROVA -> "11";
            case TRABALHO -> "5";
            case ENTREGA -> "10";
            case REAVALIACAO -> "9";
        };

        String description = "Tipo: " + event.getType().getLabel();
        if (event.getPeso() != null) description += "\nPeso: " + event.getPeso();

        Map<String, Object> eventBody = Map.of(
                "summary", event.getDescription() + " - " + disciplineName,
                "description", description,
                "start", Map.of("date", event.getDate().format(ISO_DATE)),
                "end", Map.of("date", event.getDate().plusDays(1).format(ISO_DATE)),
                "colorId", colorId,
                "reminders", Map.of(
                        "useDefault", false,
                        "overrides", List.of(
                                Map.of("method", "popup", "minutes", 1440),
                                Map.of("method", "popup", "minutes", 4320)
                        )
                )
        );

        restClient.post()
                .uri(CALENDAR_API + "/calendars/{calId}/events", calendarId)
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(eventBody)
                .retrieve()
                .body(String.class);

        log.debug("Created Google Calendar event: {}", event.getDescription());
    }

    private List<AcademicEvent> filterEvents(PlanningResult planning, List<String> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) return planning.getEvents();
        return planning.getEvents().stream()
                .filter(e -> eventIds.contains(e.getId()))
                .toList();
    }
}
