package com.codilog.back.component;

import com.codilog.back.Repository.CoordiLikeRepository;
import com.codilog.back.Repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InitData implements CommandLineRunner {
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public void run(String... args) {
        refreshTokenRepository.deleteAll();
    }
}
