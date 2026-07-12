package com.healthcare.portal.controller;

import com.healthcare.portal.dto.MedicalHistoryDTO;
import com.healthcare.portal.service.MedicalHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-history")
@RequiredArgsConstructor
public class MedicalHistoryController {

    private final MedicalHistoryService medicalHistoryService;

    /** Real-time medical history retrieval for a member, available to admins and providers. */
    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")
    public ResponseEntity<List<MedicalHistoryDTO>> getForMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(medicalHistoryService.getHistoryForMember(memberId));
    }

    /** Providers log new visit entries; admins can as well for corrections/back-office entry. */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROVIDER')")
    public ResponseEntity<MedicalHistoryDTO> addEntry(@Valid @RequestBody MedicalHistoryDTO dto) {
        return ResponseEntity.ok(medicalHistoryService.addEntry(dto));
    }
}
