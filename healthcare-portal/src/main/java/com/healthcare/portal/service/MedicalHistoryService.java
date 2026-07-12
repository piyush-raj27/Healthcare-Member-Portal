package com.healthcare.portal.service;

import com.healthcare.portal.dto.MedicalHistoryDTO;
import com.healthcare.portal.entity.MedicalHistory;
import com.healthcare.portal.entity.Member;
import com.healthcare.portal.exception.ResourceNotFoundException;
import com.healthcare.portal.repository.MedicalHistoryRepository;
import com.healthcare.portal.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicalHistoryService {

    private final MedicalHistoryRepository medicalHistoryRepository;
    private final MemberRepository memberRepository;

    /** Real-time retrieval of a member's full medical history, most recent visit first. */
    public List<MedicalHistoryDTO> getHistoryForMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
        return medicalHistoryRepository.findByMemberIdOrderByVisitDateDesc(memberId)
                .stream().map(this::toDTO).toList();
    }

    public MedicalHistoryDTO addEntry(MedicalHistoryDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + dto.getMemberId()));

        MedicalHistory entry = MedicalHistory.builder()
                .member(member)
                .visitDate(dto.getVisitDate())
                .diagnosis(dto.getDiagnosis())
                .treatment(dto.getTreatment())
                .attendingProvider(dto.getAttendingProvider())
                .diagnosisCode(dto.getDiagnosisCode())
                .notes(dto.getNotes())
                .build();

        return toDTO(medicalHistoryRepository.save(entry));
    }

    private MedicalHistoryDTO toDTO(MedicalHistory h) {
        return MedicalHistoryDTO.builder()
                .id(h.getId())
                .memberId(h.getMember().getId())
                .visitDate(h.getVisitDate())
                .diagnosis(h.getDiagnosis())
                .treatment(h.getTreatment())
                .attendingProvider(h.getAttendingProvider())
                .diagnosisCode(h.getDiagnosisCode())
                .notes(h.getNotes())
                .build();
    }
}
