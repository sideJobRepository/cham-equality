package com.chamapi.shelter.service;

import com.chamapi.RepositoryAndServiceTestSupport;
import com.chamapi.common.dto.PageResponse;
import com.chamapi.shelter.dto.response.ShelterListResponse;
import com.chamapi.shelter.entity.Shelter;
import com.chamapi.shelter.entity.ShelterImage;
import com.chamapi.shelter.enums.ShelterImageCategory;
import com.chamapi.shelter.enums.ShelterSearchFilter;
import com.chamapi.shelter.repository.ShelterImageRepository;
import com.chamapi.shelter.repository.ShelterRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@Transactional
class ShelterServiceTest extends RepositoryAndServiceTestSupport {

    @Autowired
    private ShelterService shelterService;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private ShelterImageRepository shelterImageRepository;

    @DisplayName("WITH_PHOTOS 필터는 승인된 사진이 있는 대피소만 한 줄씩 돌려주고 사진 수는 승인된 것만 센다")
    @Test
    void test1() {
        Long approved = saveShelter("사진명단테스트 가");
        Long pendingOnly = saveShelter("사진명단테스트 나");
        Long second = saveShelter("사진명단테스트 다");
        saveImage(approved, true);
        saveImage(approved, true);
        saveImage(approved, false);
        saveImage(pendingOnly, false);
        saveImage(second, true);
        shelterImageRepository.flush();

        PageResponse<ShelterListResponse> withPhotos = shelterService.findShelters(
                "사진명단테스트", ShelterSearchFilter.WITH_PHOTOS, PageRequest.of(0, 20, Sort.by("id")));
        assertThat(withPhotos.totalElements()).isEqualTo(2);
        assertThat(withPhotos.content())
                .extracting(ShelterListResponse::id, ShelterListResponse::photoCount)
                .containsExactly(tuple(approved, 2), tuple(second, 1));
    }

    private Long saveShelter(String name) {
        return shelterRepository.save(Shelter.builder().name(name).build()).getId();
    }

    private void saveImage(Long shelterId, boolean approved) {
        shelterImageRepository.save(ShelterImage.builder()
                .shelterId(shelterId)
                .fileId(0L)
                .category(ShelterImageCategory.ETC)
                .approved(approved)
                .build());
    }
}
