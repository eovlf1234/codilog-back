package com.codilog.back.service;

import com.codilog.back.Repository.CommentRepository;
import com.codilog.back.Repository.CoordiRepository;
import com.codilog.back.Repository.UserRepository;
import com.codilog.back.dto.CoordiCommentResponseDTO;
import com.codilog.back.dto.PageResponseDTO;
import com.codilog.back.entity.CoordiComment;
import com.codilog.back.entity.Coordi;
import com.codilog.back.enums.CoordiSort;
import com.codilog.back.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CoordiRepository coordiRepository;
    private final UserRepository userRepository;

    // 댓글 리스트 조회
    @Transactional(readOnly = true)
    public PageResponseDTO<CoordiCommentResponseDTO> getComment(Long coordiId, int page, CoordiSort coordiSort) {

        try{
            Pageable pageable = PageRequest.of(page, 10);

            Page<CoordiComment> comments = switch(coordiSort) {
                case LATEST -> commentRepository.findByCoordiIdOrderByCreatedAtDesc(coordiId, pageable);
                case OLDEST -> commentRepository.findByCoordiIdOrderByCreatedAtAsc(coordiId, pageable);
                default -> throw new IllegalArgumentException("지원하지 않는 정렬 기준입니다." + coordiSort);
            };

            return new PageResponseDTO<> (
                    comments.getContent().stream()
                            .map(coordiComment -> new CoordiCommentResponseDTO(
                                    coordiComment.getId(),
                                    coordiComment.getUser().getNickname(),
                                    coordiComment.getContent(),
                                    coordiComment.getCreatedAt()
                            )).toList(),
                    comments.getNumber(),
                    comments.getSize(),
                    comments.getTotalElements(),
                    comments.getTotalPages(),
                    comments.isLast(),
                    comments.isFirst()
            );
        } catch(Exception e) {
            throw new CustomException("댓글을 불러오는데 실패하였습니다.");
        }
    }

    // 댓글 작성
    @Transactional
    public Integer createComment(Long coordiId, Long userId, String content) {
        CoordiComment coordiComment = CoordiComment.builder()
                .coordi(coordiRepository.getReferenceById(coordiId))
                .user(userRepository.getReferenceById(userId))
                .content(content)
                .build();

        commentRepository.save(coordiComment);

        Coordi coordi = coordiRepository.findById(coordiId)
                .orElseThrow(() -> new CustomException("게시글이 없습니다."));

        coordi.increaseCommentCount();

        return coordi.getCommentCount();
    }
}
