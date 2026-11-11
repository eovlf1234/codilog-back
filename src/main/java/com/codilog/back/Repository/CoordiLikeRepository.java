package com.codilog.back.Repository;

import com.codilog.back.entity.Coordi;
import com.codilog.back.entity.CoordiLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CoordiLikeRepository extends JpaRepository<CoordiLike, Long> {

    // 사용자의 게시글 좋아요 여부 확인
    boolean existsByUserIdAndCoordiId(Long userId, Long coordiId);
    // 좋아요 누른 게시글 조회(1개)
    Optional<CoordiLike> findByUserIdAndCoordiId(Long userId, Long coordiId);
    // 좋아요 삭제
    void delete(CoordiLike coordilike);
    // 좋아요 누른 게시글 조회(최신순)
    @Query(
            value = """
                SELECT c1.coordi
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
                ORDER BY c1.createdAt DESC
                """,
            countQuery = """
                SELECT COUNT(c1)
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
            """
    )
    Page<Coordi> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);
    // 좋아요 누른 게시글 조회(오래된 순)
    @Query(
            value = """
                SELECT c1.coordi
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
                ORDER BY c1.createdAt ASC
                """,
            countQuery = """
                SELECT COUNT(c1)
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
            """
    )
    Page<Coordi> findByUserIdOrderByCreatedAtAsc(@Param("userId") Long userId, Pageable pageable);
    // 좋아요 누른 게시글 조회(게시글 오래된순)
    @Query(
            value = """
                SELECT c1.coordi
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
                ORDER BY c1.coordi.createdAt DESC
                """,
            countQuery = """
                SELECT COUNT(c1)
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
            """
    )
    Page<Coordi> findByUserIdOrderByCoordiCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);
    // 좋아요 누른 게시글 조회(오래된순)
    @Query(
            value = """
                SELECT c1.coordi
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
                ORDER BY c1.coordi.createdAt ASC
                """,
            countQuery = """
                SELECT COUNT(c1)
                FROM CoordiLike c1
                WHERE c1.user.id = :userId
            """
    )
    Page<Coordi> findByUserIdOrderByCoordiCreatedAtAsc(@Param("userId") Long userId, Pageable pageable);

}
