package com.healthcare.portal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "medical_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private LocalDate visitDate;

    @Column(nullable = false, length = 150)
    private String diagnosis;

    @Column(length = 500)
    private String treatment;

    @Column(length = 100)
    private String attendingProvider;

    @Column(length = 20)
    private String diagnosisCode; // e.g. ICD-10 code

    @Column(length = 500)
    private String notes;
}
