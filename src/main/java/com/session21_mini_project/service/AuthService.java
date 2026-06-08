package com.session21_mini_project.service;

import com.session21_mini_project.config.JwtTokenProvider;
import com.session21_mini_project.dto.LoginRequest;
import com.session21_mini_project.dto.LoginResponse;
import com.session21_mini_project.dto.TokenRefreshResponse;
import com.session21_mini_project.exception.BadRequestException;
import com.session21_mini_project.exception.ResourceNotFoundException;
import com.session21_mini_project.exception.UnauthorizedException;
import com.session21_mini_project.model.User;
import com.session21_mini_project.repository.DataStore;
import com.session21_mini_project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private DataStore dataStore;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Tài khoản hoặc mật khẩu không chính xác"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Tài khoản hoặc mật khẩu không chính xác");
        }

        if (!user.isActive()) {
            throw new BadRequestException("Tài khoản của bạn đã bị khóa");
        }

        String accessToken = tokenProvider.generateAccessToken(user.getUsername(), user.getRole().name());
        String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    public TokenRefreshResponse refreshToken(String refreshToken) {
        if (refreshToken == null || !tokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Refresh Token không hợp lệ hoặc đã hết hạn");
        }

        if (dataStore.revokedTokens.contains(refreshToken)) {
            throw new UnauthorizedException("Refresh Token này đã bị thu hồi");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Người dùng không tồn tại"));

        // Kiểm tra xem token có được sinh ra trước thời điểm Admin thu hồi quyền truy cập không
        Date issuedAt = tokenProvider.getIssuedAtFromToken(refreshToken);
        if (issuedAt.getTime() < user.getMinTokenValidTimestamp()) {
            throw new UnauthorizedException("Tài khoản đã bị Admin thu hồi quyền truy cập, vui lòng đăng nhập lại");
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("Tài khoản đã bị khóa");
        }

        String newAccessToken = tokenProvider.generateAccessToken(user.getUsername(), user.getRole().name());
        return new TokenRefreshResponse(newAccessToken, refreshToken);
    }

    public void logout(String accessToken, String refreshToken) {
        if (accessToken != null) {
            dataStore.revokedTokens.add(accessToken);
        }
        if (refreshToken != null) {
            dataStore.revokedTokens.add(refreshToken);
        }
    }

    public void revokeUserAccess(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản để thu hồi quyền"));
        
        user.setMinTokenValidTimestamp(System.currentTimeMillis());
        userRepository.save(user);
    }
}
