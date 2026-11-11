package com.codilog.back.controller;

import com.codilog.back.dto.ApiResponse;
import com.codilog.back.dto.CoordiCommentResponseDTO;
import com.codilog.back.dto.PageResponseDTO;
import com.codilog.back.enums.CoordiSort;
import com.codilog.back.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/coordi")
public class CommentController {

    private final CommentService commentService;

    // 댓글 리스트
    @GetMapping("/{coordiId}/comment")
    public ResponseEntity<ApiResponse<PageResponseDTO<CoordiCommentResponseDTO>>> getComment(@PathVariable Long coordiId,
                                                                                             @RequestParam int page,
                                                                                             @RequestParam CoordiSort sort) {

        PageResponseDTO<CoordiCommentResponseDTO> coordiCommentResponseDTOS = commentService.getComment(coordiId, page, sort);

        return ResponseEntity.ok(new ApiResponse<>(true, "댓글 리스트 불러오기", coordiCommentResponseDTOS));
    }

    // 댓글 생성
    @PostMapping("/{coordiId}/comment")
    public ResponseEntity<ApiResponse<Integer>> createComment(@PathVariable Long coordiId,
                                                           @AuthenticationPrincipal Long userId,
                                                           @RequestBody String content) {

        Integer commentCount = commentService.createComment(coordiId, userId, content);

        return ResponseEntity.ok(new ApiResponse<>(true, "댓글 작성", commentCount));
    }
}
