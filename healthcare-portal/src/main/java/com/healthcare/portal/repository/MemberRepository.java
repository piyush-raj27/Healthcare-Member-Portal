package com.healthcare.portal.repository;

import com.healthcare.portal.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByMemberId(String memberId);

    @Query("SELECT m FROM Member m WHERE " +
           "LOWER(m.firstName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
           "LOWER(m.lastName) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
           "LOWER(m.memberId) LIKE LOWER(CONCAT('%', :term, '%'))")
    Page<Member> search(@Param("term") String term, Pageable pageable);
}
