package com.healthcare.portal.service;

import com.healthcare.portal.dto.MemberDTO;
import com.healthcare.portal.entity.Member;
import com.healthcare.portal.exception.ResourceNotFoundException;
import com.healthcare.portal.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    public Page<MemberDTO> search(String term, Pageable pageable) {
        Page<Member> results = (term == null || term.isBlank())
                ? memberRepository.findAll(pageable)
                : memberRepository.search(term.trim(), pageable);
        return results.map(this::toDTO);
    }

    public MemberDTO getById(Long id) {
        return toDTO(memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id)));
    }

    public MemberDTO getByMemberId(String memberId) {
        return toDTO(memberRepository.findByMemberId(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with memberId " + memberId)));
    }

    public MemberDTO create(MemberDTO dto) {
        Member member = Member.builder()
                .memberId(generateMemberId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .dateOfBirth(dto.getDateOfBirth())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .planType(dto.getPlanType())
                .active(true)
                .build();
        return toDTO(memberRepository.save(member));
    }

    public MemberDTO update(Long id, MemberDTO dto) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));

        member.setFirstName(dto.getFirstName());
        member.setLastName(dto.getLastName());
        member.setDateOfBirth(dto.getDateOfBirth());
        member.setPhone(dto.getPhone());
        member.setEmail(dto.getEmail());
        member.setPlanType(dto.getPlanType());
        return toDTO(memberRepository.save(member));
    }

    public void deactivate(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));
        member.setActive(false);
        memberRepository.save(member);
    }

    private String generateMemberId() {
        return "MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private MemberDTO toDTO(Member m) {
        return MemberDTO.builder()
                .id(m.getId())
                .memberId(m.getMemberId())
                .firstName(m.getFirstName())
                .lastName(m.getLastName())
                .dateOfBirth(m.getDateOfBirth())
                .phone(m.getPhone())
                .email(m.getEmail())
                .planType(m.getPlanType())
                .active(m.isActive())
                .build();
    }
}
