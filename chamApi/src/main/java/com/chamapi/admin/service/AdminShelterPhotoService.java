package com.chamapi.admin.service;

import com.chamapi.common.dto.PageResponse;
import com.chamapi.file.dto.response.FileViewResponse;
import com.chamapi.file.service.S3FileService;
import com.chamapi.shelter.dto.response.ShelterPhotoResponse;
import com.chamapi.shelter.dto.response.ShelterPhotoSummaryResponse;
import com.chamapi.shelter.repository.ShelterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 사진이 등록된 대피소 조회. 앱 지도에 나가는 것과 같은 승인된 사진만 다룬다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminShelterPhotoService {

    private final ShelterRepository shelterRepository;
    private final S3FileService s3FileService;

    public PageResponse<ShelterPhotoSummaryResponse> findSheltersWithPhotos(String keyword, Pageable pageable) {
        return PageResponse.from(shelterRepository.searchSheltersWithPhotos(keyword, pageable));
    }

    public List<ShelterPhotoResponse> findPhotos(Long shelterId) {
        return shelterRepository.findImagesByShelterId(shelterId).stream()
                .map(image -> {
                    FileViewResponse file = s3FileService.getFileForView(image.getFileId());
                    return new ShelterPhotoResponse(
                            image.getFileId(),
                            image.getCategory(),
                            image.getImageDescription(),
                            file.getUrl(),
                            file.getFileName());
                })
                .toList();
    }
}
