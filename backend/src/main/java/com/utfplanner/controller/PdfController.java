package com.utfplanner.controller;

import com.utfplanner.dto.ApiDtos;
import com.utfplanner.model.PlanningResult;
import com.utfplanner.service.PdfParsingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final PdfParsingService pdfService;

    public PdfController(PdfParsingService pdfService) {
        this.pdfService = pdfService;
    }

    @PostMapping("/parse")
    public ResponseEntity<ApiDtos.ParseResponse> parsePdf(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            PlanningResult result = pdfService.parsePdf(file);

            ApiDtos.ParseResponse response = ApiDtos.ParseResponse.builder()
                    .id(result.getId())
                    .disciplineName(result.getDisciplineName())
                    .code(result.getCode())
                    .professor(result.getProfessor())
                    .semester(result.getSemester())
                    .formula(result.getFormula())
                    .events(result.getEvents())
                    .totalEvents(result.getEvents().size())
                    .build();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/parse/{id}")
    public ResponseEntity<ApiDtos.ParseResponse> getParseResult(@PathVariable String id) {
        return pdfService.getById(id)
                .map(result -> ResponseEntity.ok(ApiDtos.ParseResponse.builder()
                        .id(result.getId())
                        .disciplineName(result.getDisciplineName())
                        .code(result.getCode())
                        .professor(result.getProfessor())
                        .semester(result.getSemester())
                        .formula(result.getFormula())
                        .events(result.getEvents())
                        .totalEvents(result.getEvents().size())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
    }
}
