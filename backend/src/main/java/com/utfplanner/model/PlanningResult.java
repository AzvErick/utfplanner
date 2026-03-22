package com.utfplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanningResult {
    private String id;
    private String disciplineName;
    private String code;
    private String professor;
    private String semester;
    private String formula;
    private List<AcademicEvent> events;
}
