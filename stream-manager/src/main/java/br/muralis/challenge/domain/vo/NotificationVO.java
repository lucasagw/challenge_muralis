package br.muralis.challenge.domain.vo;

import br.muralis.challenge.domain.enums.PressureAnomalyType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Builder
@Data
public class NotificationVO {

    private String message;

    private PressureAnomalyType type;

    private Object value;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
