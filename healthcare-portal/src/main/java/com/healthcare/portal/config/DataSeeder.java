package com.healthcare.portal.config;

import com.healthcare.portal.entity.*;
import com.healthcare.portal.repository.MedicalHistoryRepository;
import com.healthcare.portal.repository.MemberRepository;
import com.healthcare.portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Seeds a couple of demo accounts and sample members on first run so the
 * portal is usable out of the box. Safe to disable/remove for production.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final MedicalHistoryRepository medicalHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedMembers();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.save(User.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .fullName("Portal Administrator")
                .role(Role.ADMIN)
                .enabled(true)
                .build());

        userRepository.save(User.builder()
                .username("dr.rao")
                .password(passwordEncoder.encode("Provider@123"))
                .fullName("Dr. Ananya Rao")
                .role(Role.PROVIDER)
                .enabled(true)
                .build());
    }

    private void seedMembers() {
        if (memberRepository.count() > 0) return;

        Member m1 = memberRepository.save(Member.builder()
                .memberId("MBR-100001")
                .firstName("Rahul")
                .lastName("Sharma")
                .dateOfBirth(LocalDate.of(1988, 4, 12))
                .phone("9876500001")
                .email("rahul.sharma@example.com")
                .planType("Gold")
                .active(true)
                .build());

        Member m2 = memberRepository.save(Member.builder()
                .memberId("MBR-100002")
                .firstName("Sneha")
                .lastName("Iyer")
                .dateOfBirth(LocalDate.of(1995, 9, 30))
                .phone("9876500002")
                .email("sneha.iyer@example.com")
                .planType("Silver")
                .active(true)
                .build());

        medicalHistoryRepository.save(MedicalHistory.builder()
                .member(m1)
                .visitDate(LocalDate.of(2026, 5, 10))
                .diagnosis("Type 2 Diabetes - routine follow up")
                .treatment("Metformin dosage review")
                .attendingProvider("Dr. Ananya Rao")
                .diagnosisCode("E11.9")
                .notes("HbA1c improved from last visit")
                .build());

        medicalHistoryRepository.save(MedicalHistory.builder()
                .member(m2)
                .visitDate(LocalDate.of(2026, 6, 2))
                .diagnosis("Seasonal allergic rhinitis")
                .treatment("Antihistamine prescribed")
                .attendingProvider("Dr. Ananya Rao")
                .diagnosisCode("J30.2")
                .notes("Advised follow-up if symptoms persist beyond 2 weeks")
                .build());
    }
}
