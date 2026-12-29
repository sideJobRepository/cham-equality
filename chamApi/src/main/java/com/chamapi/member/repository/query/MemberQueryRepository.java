package com.chamapi.member.repository.query;

import com.chamapi.member.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface MemberQueryRepository {

    /** 관리자 회원 검색. keyword 가 비면 전체, 있으면 이름 또는 이메일 부분 일치. */
    Page<Member> searchByNameOrEmail(String keyword, Pageable pageable);

    /** since 이후 가입한 회원의 가입 시각(이용자 통계용). 탈퇴하면 행이 지워져 빠진다. */
    List<LocalDateTime> findCreateDatesSince(LocalDateTime since);
}
