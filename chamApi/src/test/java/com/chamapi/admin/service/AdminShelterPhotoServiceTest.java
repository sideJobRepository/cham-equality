package com.chamapi.admin.service;

import com.chamapi.RepositoryAndServiceTestSupport;
import com.chamapi.common.dto.PageResponse;
import com.chamapi.shelter.dto.response.ShelterPhotoSummaryResponse;
import com.chamapi.shelter.entity.Shelter;
import com.chamapi.shelter.entity.ShelterImage;
import com.chamapi.shelter.enums.ShelterImageCategory;
import com.chamapi.shelter.repository.ShelterImageRepository;
import com.chamapi.shelter.repository.ShelterRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class AdminShelterPhotoServiceTest extends RepositoryAndServiceTestSupport {

    @Autowired
    private AdminShelterPhotoService adminShelterPhotoService;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private ShelterImageRepository shelterImageRepository;

    @DisplayName("승인된 사진이 있는 대피소만 한 줄씩 나오고 사진 수는 승인된 것만 센다")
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

        PageResponse<ShelterPhotoSummaryResponse> all =
                adminShelterPhotoService.findSheltersWithPhotos(" 사진명단테스트 ", PageRequest.of(0, 20));
        assertThat(all.totalElements()).isEqualTo(2);
        assertThat(all.content()).extracting(ShelterPhotoSummaryResponse::shelterId)
                .containsExactlyInAnyOrder(approved, second);
        assertThat(all.content()).filteredOn(row -> row.shelterId().equals(approved))
                .singleElement()
                .satisfies(row -> {
                    assertThat(row.photoCount()).isEqualTo(2);
                    assertThat(row.lastPhotoDate()).isNotNull();
                });

        PageResponse<ShelterPhotoSummaryResponse> firstPage =
                adminShelterPhotoService.findSheltersWithPhotos("사진명단테스트", PageRequest.of(0, 1));
        assertThat(firstPage.content()).hasSize(1);
        assertThat(firstPage.totalPages()).isEqualTo(2);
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
