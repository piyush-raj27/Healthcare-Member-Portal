package com.healthcare.portal.repository;

import com.healthcare.portal.entity.MedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Long> {
    List<MedicalHistory> findByMemberIdOrderByVisitDateDesc(Long memberId);
}
