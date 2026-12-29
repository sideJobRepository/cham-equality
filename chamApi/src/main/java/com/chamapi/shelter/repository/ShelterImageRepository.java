package com.chamapi.shelter.repository;

import com.chamapi.shelter.entity.ShelterImage;
import com.chamapi.shelter.enums.ShelterImageCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ShelterImageRepository extends JpaRepository<ShelterImage, Long> {

    List<ShelterImage> findAllByFileIdIn(Collection<Long> fileIds);

    List<ShelterImage> findAllByShelterIdAndCategoryOrderByIdAsc(Long shelterId, ShelterImageCategory category);

    /** 대피소별 승인된 사진 수. 각 행은 [shelterId, 개수]이고 사진이 없는 대피소는 빠진다. */
    @Query("SELECT i.shelterId, COUNT(i) FROM ShelterImage i " +
            "WHERE i.shelterId IN :shelterIds AND i.approved = true GROUP BY i.shelterId")
    List<Object[]> countApprovedByShelterIdIn(@Param("shelterIds") Collection<Long> shelterIds);

    void deleteAllByFileIdIn(Collection<Long> fileIds);
}
