package br.muralis.challenge.domain.enums;

import lombok.Getter;

@Getter
public enum PressureAnomalyType {

    POSSIBLE_LEAK("Alerta de possível sinal de vazamento!"),
    OVER_PRESSURE("Alerta de pressão acima do permitido!");

    private final String defaultMessage;

    PressureAnomalyType(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }
}