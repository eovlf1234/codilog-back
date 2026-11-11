package com.codilog.back.Repository;

import com.codilog.back.entity.CoordiComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<CoordiComment, Long> {
    Page<CoordiComment> findByCoordiIdOrderByCreatedAtDesc(Long coordiId, Pageable pageable);
    Page<CoordiComment> findByCoordiIdOrderByCreatedAtAsc(long coordiId, Pageable pageable);
}
