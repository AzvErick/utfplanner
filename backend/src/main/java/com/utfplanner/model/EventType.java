package com.utfplanner.model;

public enum EventType {
    PROVA("Avaliação", "#FF4757"),
    TRABALHO("Trabalho", "#FFD600"),
    ENTREGA("Entrega", "#2ED573"),
    REAVALIACAO("Reavaliação", "#5B9BFF");

    private final String label;
    private final String color;

    EventType(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }
    public String getColor() { return color; }
}
