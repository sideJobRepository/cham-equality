package com.chamapi.shelter.repository;

import com.chamapi.shelter.dto.query.ShelterSearchCondition;
import com.chamapi.shelter.dto.response.ShelterPhotoSummaryResponse;
import com.chamapi.shelter.entity.Shelter;
import com.chamapi.shelter.entity.ShelterImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ShelterQueryRepository {

    List<Shelter> searchByCondition(ShelterSearchCondition condition);

    List<Shelter> findAllWithPlaceAndRegion();

    List<ShelterImage> findImagesByShelterId(Long shelterId);

    Map<Long, List<ShelterImage>> findImagesGroupedByShelterId(List<Long> shelterIds);

    /** 승인된 사진이 있는 대피소 목록. 사진이 최근에 올라온 순. keyword는 시설명·주소·구주소 부분 일치. */
    Page<ShelterPhotoSummaryResponse> searchSheltersWithPhotos(String keyword, Pageable pageable);
}
