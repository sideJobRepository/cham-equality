package com.chamapi.shelter.dto.response;

import com.chamapi.shelter.enums.ShelterType;

import java.time.LocalDateTime;

/** 승인된 사진이 있는 대피소 한 줄. lastPhotoDate는 가장 최근 사진이 올라온 시각. */
public record ShelterPhotoSummaryResponse(
        Long shelterId,
        String name,
        ShelterType shelterType,
        String address,
        Long photoCount,
        LocalDateTime lastPhotoDate
) {
}
