package com.chamapi.shelter.dto.response;

import com.chamapi.shelter.enums.ShelterImageCategory;

public record ShelterPhotoResponse(
        Long fileId,
        ShelterImageCategory category,
        String description,
        String url,
        String fileName
) {
}
