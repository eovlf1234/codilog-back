package com.codilog.back.Repository;

import com.codilog.back.entity.CoordiImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CoordiImageRepository extends JpaRepository<CoordiImage, Long> {
    // 게시글id에 해당하는 이미지
    List<CoordiImage> findByCoordi_idOrderByImageOrderAsc(Long coordiId);
    // 유저id에 해당하는 이미지이름
    @Query(value = """
            SELECT ci.publicId
              FROM CoordiImage ci
             WHERE ci.coordi.user.id = :UserId
           """)
    List<String> findPublicIdsByUserId(@Param("UserId") Long UserId);

}
