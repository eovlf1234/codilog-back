package com.codilog.back.service;

import com.codilog.back.Repository.CoordiImageRepository;
import com.codilog.back.Repository.CoordiLikeRepository;
import com.codilog.back.Repository.CoordiRepository;
import com.codilog.back.Repository.UserRepository;
import com.codilog.back.dto.CoordiEditResponseDTO;
import com.codilog.back.dto.CoordiResponseDTO;
import com.codilog.back.dto.CoordiLikeResponseDTO;
import com.codilog.back.dto.PageResponseDTO;
import com.codilog.back.entity.*;
import com.codilog.back.enums.CoordiSort;
import com.codilog.back.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CoordiService {

    private final UserRepository userRepository;
    private final CoordiRepository coordiRepository;
    private final FileStorageService fileStorageService;
    private final CoordiLikeRepository coordiLikeRepository;
    private final CoordiImageRepository coordiImageRepository;

    // 코디 글쓰기
    @Transactional
    public void createCoordi (Long userId, String content, List<MultipartFile> images) throws IOException {

        try {
            User user = userRepository.getReferenceById(userId);

            Coordi coordi = Coordi.builder()
                    .user(user)
                    .content(content)
                    .build();

            if(images != null) {
                int order = 0;

                for(MultipartFile image : images) {

                    if(!image.isEmpty()) {

                        coordi.addImage(createCoordiImage(image, order++));
                    }
                }
            }

            coordiRepository.save(coordi);

        } catch(Exception e) {
            throw new CustomException("게시글을 작성하는데 실패하였습니다.");
        }

    }

    // 코디 게시글 리스트 조회
    @Transactional(readOnly = true)
    public PageResponseDTO<CoordiResponseDTO> getCoordis(Long userId, int page) {

        try {
            Pageable pageable = PageRequest.of(page, 5);

            // 게시글
            Page<Coordi> coordis = coordiRepository.findAllByOrderByCreatedAtDesc(pageable);


            return new PageResponseDTO<>(
                    coordis.getContent().stream()
                            .map(coordi -> new CoordiResponseDTO(
                                    coordi.getId(),
                                    coordi.getUser().getNickname(),
                                    coordi.getContent(),
                                    coordi.getCreatedAt(),
                                    coordi.getUpdatedAt(),
                                    coordiLikeRepository.existsByUserIdAndCoordiId(userId, coordi.getId()), // 좋아요 여부
                                    coordi.getLikeCount(),
                                    coordi.getCommentCount(),
                                    coordi.getImages()
                                            .stream()
                                            .map(CoordiImage::getImageUrl)
                                            .toList()
                            ))
                            .toList(),
                    coordis.getNumber(),
                    coordis.getSize(),
                    coordis.getTotalElements(),
                    coordis.getTotalPages(),
                    coordis.isLast(),
                    coordis.isFirst()
            );

        } catch(Exception e) {
            throw new CustomException("게시글을 불러오는데 실패하였습니다.");
        }
    }

    // 내 코디 게시글 리스트 조회(마이페이지)
    @Transactional(readOnly = true)
    public PageResponseDTO<CoordiResponseDTO> getMyCoordis(Long userId, int page, CoordiSort coordiSort) {

        try {
            Pageable pageable = PageRequest.of(page, 5);

            Page<Coordi> coordis = switch (coordiSort) {
                case LATEST -> coordiRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable);
                case OLDEST -> coordiRepository.findByUser_IdOrderByCreatedAtAsc(userId, pageable);
                default -> throw new IllegalArgumentException("지원하지 않는 정렬 기준입니다." + coordiSort);
            };

            return new PageResponseDTO<>(
                    coordis.getContent().stream()
                            .map(coordi -> new CoordiResponseDTO(
                                    coordi.getId(),
                                    coordi.getUser().getNickname(),
                                    coordi.getContent(),
                                    coordi.getCreatedAt(),
                                    coordi.getUpdatedAt(),
                                    coordiLikeRepository.existsByUserIdAndCoordiId(userId, coordi.getId()), // 좋아요 여부
                                    coordi.getLikeCount(),
                                    coordi.getCommentCount(),
                                    coordi.getImages()
                                            .stream()
                                            .map(CoordiImage::getImageUrl)
                                            .toList()
                            ))
                            .toList(),
                    coordis.getNumber(),
                    coordis.getSize(),
                    coordis.getTotalElements(),
                    coordis.getTotalPages(),
                    coordis.isLast(),
                    coordis.isFirst()
            );

        } catch(Exception e) {
            throw new CustomException("게시글을 불러오는데 실패하였습니다.");
        }


    }

    // 좋아요 처리(좋아요 누를 시)
    @Transactional
    public CoordiLikeResponseDTO modifyCoordiLike(Long userId, Long coordiId) {

        Optional<CoordiLike> coordiLike = coordiLikeRepository.findByUserIdAndCoordiId(userId, coordiId);

        Coordi coordi = coordiRepository.findById(coordiId)
                .orElseThrow(() -> new CustomException("게시글이 없습니다."));

        // 좋아요 있을 시
        if(coordiLike.isPresent()) {
            coordiLikeRepository.delete(coordiLike.get());
            coordi.decreaseLikeCount();

            return new CoordiLikeResponseDTO(
                    false,
                    coordi.getLikeCount()
            );
        }

        // 좋아요 없을 시
        CoordiLike coordiLikeData = CoordiLike.builder()
                .user(userRepository.getReferenceById(userId))
                .coordi(coordi)
                .build();

        coordiLikeRepository.save(coordiLikeData);

        coordi.increaseLikeCount();

        return new CoordiLikeResponseDTO(
                true,
                coordi.getLikeCount()
        );
    }

    // 수정할 게시물 조회
    @Transactional(readOnly = true)
    public CoordiEditResponseDTO getEditCoordi(Long userId, Long coordiId) {
        Coordi coordi = coordiRepository.findByUser_idAndId(userId, coordiId);

        return new CoordiEditResponseDTO(coordi.getContent(),
                coordi.getImages().stream()
                .map(CoordiImage::getImageUrl)
                .toList());
    }

    // 게시물 수정
    @Transactional
    public void modifyCoordi(Long userId, Long coordiId, String content, List<String> deletedImages, List<MultipartFile> images) throws IOException {

        try {
            Coordi coordi = coordiRepository.findByUser_idAndId(userId, coordiId);

            coordi.updateContent(content);

            List<CoordiImage> coordiImages = coordiImageRepository.findByCoordi_idOrderByImageOrderAsc(coordiId);

            // 이미지 삭제 및 정렬
            if(deletedImages != null) {
                coordiImages.removeIf(image -> {
                    String imageUrl = image.getImageUrl();

                    if(deletedImages.contains(imageUrl)) {
                        // 파일에서 삭제
                        fileStorageService.delete(image.getPublicId());
                        // db에서 삭제
                        coordiImageRepository.delete(image);
                        // coordiImages 리스트에서 삭제
                        return true;
                    }

                    return false;
                });

                for(int i = 0; i < coordiImages.size(); i++) {
                    coordiImages.get(i).updateImageOrder(i);
                }
            }

            // 새 이미지 추가
            if(images != null) {
                int order = coordiImages.size();

                for(MultipartFile image : images) {

                    if(!image.isEmpty()) {
                        CoordiImage coordiImage = createCoordiImage(image, order++);
                        coordiImage.setCoordi(coordi);

                        coordiImageRepository.save(coordiImage);
                    }
                }
            }

        } catch(Exception e) {
            throw new CustomException("게시글 수정에 실패하였습니다.");
        }



    }

    // 게시글 삭제
    @Transactional
    public void deleteCoordi(Long userId, Long coordiId) {
        try {
            // 이미지 삭제
            List<CoordiImage> coordiImages = coordiImageRepository.findByCoordi_idOrderByImageOrderAsc(coordiId);
            for(CoordiImage coordiImage: coordiImages) {
                fileStorageService.delete(coordiImage.getPublicId());
            }
            // 파일에서 삭제
            coordiRepository.deleteByUser_idAndId(userId, coordiId);
        } catch(Exception e) {
            throw new CustomException("게시글 삭제에 실패하였습니다.");
        }

    }

    // 내 좋아요 게시글 조회
    @Transactional
    public PageResponseDTO<CoordiResponseDTO> getMyLikeCoordis(Long userId, int page, CoordiSort coordiSort) {

        try {
            Pageable pageable = PageRequest.of(page, 5);

            Page<Coordi> coordis = switch(coordiSort) {
                case LATEST -> coordiLikeRepository.findByUserIdOrderByCoordiCreatedAtDesc(userId, pageable);
                case OLDEST -> coordiLikeRepository.findByUserIdOrderByCoordiCreatedAtAsc(userId, pageable);
                case LIKE_LATEST -> coordiLikeRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
                case LIKE_OLDEST -> coordiLikeRepository.findByUserIdOrderByCreatedAtAsc(userId, pageable);
            };

            return new PageResponseDTO<>(
                    coordis.getContent().stream()
                            .map(coordi -> new CoordiResponseDTO(
                                    coordi.getId(),
                                    coordi.getUser().getNickname(),
                                    coordi.getContent(),
                                    coordi.getCreatedAt(),
                                    coordi.getUpdatedAt(),
                                    coordiLikeRepository.existsByUserIdAndCoordiId(userId, coordi.getId()), // 좋아요 여부
                                    coordi.getLikeCount(),
                                    coordi.getCommentCount(),
                                    coordi.getImages()
                                            .stream()
                                            .map(CoordiImage::getImageUrl)
                                            .toList()
                            ))
                            .toList(),
                    coordis.getNumber(),
                    coordis.getSize(),
                    coordis.getTotalElements(),
                    coordis.getTotalPages(),
                    coordis.isLast(),
                    coordis.isFirst()
            );

        } catch(Exception e) {
            throw new CustomException("게시글을 불러오는데 실패하였습니다.");
        }
    }

    // 회원탈퇴 시 모든 게시글 삭제
    public void deleteCoordis(Long userId) {
        // 서버 이미지 삭제
        List<String> publicIds = coordiImageRepository.findPublicIdsByUserId(userId);
        for(String publicId : publicIds) {
            fileStorageService.delete(publicId);
        }
        // 게시글 삭제
        coordiRepository.deleteByUser_id(userId);
    }

    // 회원탈퇴 시 모든 좋아요, 댓글 수 감소
    public void decreaseLikeAndCommentCount(Long userId) {
        coordiRepository.decreaseLikeCountBeforeWithdraw(userId);
        coordiRepository.decreaseCommentCountBeforeWithdraw(userId);
    }

    // 이미지 업로드 및 엔티티 생성
    private CoordiImage createCoordiImage(MultipartFile image, int order) throws IOException {

        FileStorageService.UploadedImage uploadedImage = fileStorageService.save(image);

        return CoordiImage.builder()
                .imageUrl(uploadedImage.imageUrl())
                .publicId(uploadedImage.publicId())
                .imageOrder(order)
                .build();
    }
}