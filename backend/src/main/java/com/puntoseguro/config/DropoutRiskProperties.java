package com.puntoseguro.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@Getter
@Setter
@ConfigurationProperties("puntoseguro.dropout-risk")
public class DropoutRiskProperties {
    @Min(1) @Max(365) private int windowDays = 30;
    @Min(1) private int absentDays = 3;
    @Min(1) private int gradeSample = 2;
    @DecimalMin("0.0") @DecimalMax("10.0") private double gradeThreshold = 5.0;
    @Min(1) @Max(3) private int minimumSignals = 2;
}
