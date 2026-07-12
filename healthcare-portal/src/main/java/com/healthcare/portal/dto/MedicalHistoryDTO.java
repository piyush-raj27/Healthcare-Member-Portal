package com.healthcare.portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryDTO {

    private Long id;

    @NotNull(message = "Member id is required")
    private Long memberId;

    @NotNull(message = "Visit date is required")
    private LocalDate visitDate;

    @NotBlank(message = "Diagnosis is required")
    private String diagnosis;

    private String treatment;
    private String attendingProvider;
    private String diagnosisCode;
    private String notes;
}
