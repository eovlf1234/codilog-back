package com.codilog.back.Repository;

import com.codilog.back.entity.Coordi;
import com.codilog.back.entity.CoordiImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

public interface CoordiRepository extends JpaRepository<Coordi, Long> {

    // 코디 게시글 찾기
    Page<Coordi> findAllByOrderByCreatedAtDesc(Pageable pageable);
    // 내 코디 게시글(마이페이지) 찾기 (최근순)
    Page<Coordi> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    // 내 코디 게시글(마이페이지) 찾기 (오래된순)
    Page<Coordi> findByUser_IdOrderByCreatedAtAsc(Long userId, Pageable pageable);
    // id에 맞는 코디게시글 찾기
    Coordi findByUser_idAndId(Long userId, Long coordiId);
    // id메 맞는 코디게시글 삭제
    void deleteByUser_idAndId(Long userId, Long coordiId);
    // 특정 유저 모든 게시글 삭제
    void deleteByUser_id(Long userId);
    // 연관된 좋아요 수 조정
    @Modifying
    @Query(value = """
            UPDATE coordi
               SET like_count = like_count-1
             WHERE id IN (
                    SELECT coordi_id
                      FROM coordi_likes
                     WHERE user_id = :user_id
                )
            """, nativeQuery = true)
    int decreaseLikeCountBeforeWithdraw(@Param("user_id") Long userId);

    // 연관된 댓글 수 조정
    @Modifying
    @Query(value= """
            UPDATE coordi c1
              JOIN (SELECT coordi_id, count(*) as delete_count
                      FROM coordi_comments
                     WHERE user_id = :user_id
                     GROUP BY coordi_id) c2
                ON c1.id = c2.coordi_id
               SET c1.comment_count = c1.comment_count - c2.delete_count
            """, nativeQuery = true)
    int decreaseCommentCountBeforeWithdraw(@Param("user_id") Long userId);
}
