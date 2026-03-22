package com.utfplanner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicEvent {
    private String id;
    private LocalDate date;
    private String description;
    private EventType type;
    private Integer peso;
    private String weekday;
}
