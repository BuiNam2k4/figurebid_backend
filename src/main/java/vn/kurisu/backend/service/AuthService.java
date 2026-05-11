package vn.kurisu.backend.service;

import vn.kurisu.backend.dto.AuthRequest;
import vn.kurisu.backend.dto.AuthResponse;
import vn.kurisu.backend.dto.RegisterRequest;
import vn.kurisu.backend.dto.TokenRefreshRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    AuthResponse refreshToken(TokenRefreshRequest request);
}