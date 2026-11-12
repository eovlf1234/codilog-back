package com.codilog.back.controller;

import com.codilog.back.dto.*;
import com.codilog.back.enums.CoordiSort;
import com.codilog.back.service.CoordiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/coordi")
public class CoordiController {

    private final CoordiService coordiService;

    // 코디 게시글 생성
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createCoordi(@AuthenticationPrincipal Long userId,
                                                          @RequestPart("content") String content,
                                                          @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {

        coordiService.createCoordi(userId,content,images);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "게시글이 작성되었습니다.", null));
    }

    // 코디 게시글 리스트
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDTO<CoordiResponseDTO>>> getCoordis(@AuthenticationPrincipal Long userId,
                                                                           @RequestParam(defaultValue = "0") int page) {

        PageResponseDTO<CoordiResponseDTO> coordis = coordiService.getCoordis(userId, page);

        return ResponseEntity.ok(new ApiResponse<>(true, "게시글 조회", coordis));
    }

    // 내 코디 게시글 리스트(마이페이지)
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PageResponseDTO<CoordiResponseDTO>>> getMyCoordis(@AuthenticationPrincipal Long userId,
                                                                                        @RequestParam(defaultValue = "0") int page,
                                                                                        @RequestParam CoordiSort coordiSort) {

        PageResponseDTO<CoordiResponseDTO> coordis = coordiService.getMyCoordis(userId, page, coordiSort);

        return ResponseEntity.ok(new ApiResponse<>(true, "내 게시글 조회", coordis));
    }

    // 좋아요
    @PostMapping("/{coordiId}/like")
    public ResponseEntity<ApiResponse<CoordiLikeResponseDTO>> getLike(@AuthenticationPrincipal Long userId,
                                                                      @PathVariable Long coordiId) {

        CoordiLikeResponseDTO coordiLikeResponseDTO = coordiService.modifyCoordiLike(userId, coordiId);

        return ResponseEntity.ok(new ApiResponse<>(true, "좋아요", coordiLikeResponseDTO));

    }

    // 게시글 조회(수정 페이지)
    @GetMapping("/{coordiId}")
    public ResponseEntity<ApiResponse<CoordiEditResponseDTO>> getEditCoordi(@AuthenticationPrincipal Long userId,
                                                                            @PathVariable Long coordiId) {

        CoordiEditResponseDTO coordiEditResponseDTO = coordiService.getEditCoordi(userId, coordiId);

        return ResponseEntity.ok(new ApiResponse<>(true, "수정할 게시물", coordiEditResponseDTO));
    }

    // 게시글 수정
    @PatchMapping("/{coordiId}")
    public ResponseEntity<ApiResponse<Void>> modifyCoordi(@AuthenticationPrincipal Long userId,
                                                          @PathVariable Long coordiId,
                                                          @RequestPart(value = "content", required = false) String content,
                                                          @RequestParam(value = "deletedImages", required = false) List<String> deletedImages,
                                                          @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {

        coordiService.modifyCoordi(userId, coordiId, content, deletedImages, images);

        return ResponseEntity.ok(new ApiResponse<>(true, "게시글이 수정되었습니다.", null));
    }

    // 게시글 삭제
    @DeleteMapping("/{coordiId}")
    public ResponseEntity<ApiResponse<Void>> deleteCoordi(@AuthenticationPrincipal Long userId,
                                                          @PathVariable Long coordiId) {

        coordiService.deleteCoordi(userId, coordiId);

        return ResponseEntity.ok(new ApiResponse<>(true, "게시글이 삭제되었습니다.", null));
    }

    // 좋아요 누른 게시글 조회
    @GetMapping("/my/like")
    public ResponseEntity<ApiResponse<PageResponseDTO<CoordiResponseDTO>>> getMyLikeCoordi(@AuthenticationPrincipal Long userId,
                                                                  @RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam CoordiSort coordiSort) {

        PageResponseDTO<CoordiResponseDTO> coordis = coordiService.getMyLikeCoordis(userId, page, coordiSort);

        return ResponseEntity.ok(new ApiResponse<>(true, "내 좋아요 게시글 조회", coordis));

    }
}
