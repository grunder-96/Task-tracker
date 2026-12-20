package org.edu.pet.task_tracker_backend.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_backend.dto.auth.UserTokenAuth;
import org.edu.pet.task_tracker_backend.exception.UserNotFoundException;
import org.edu.pet.task_tracker_backend.repository.UserRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER_PREFIX = "Bearer ";

    private final JwtAccessTokenProvider accessTokenProvider;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (StringUtils.hasText(header) && header.startsWith(AUTH_HEADER_PREFIX)) {

            try {

                String token = header.substring(AUTH_HEADER_PREFIX.length());

                UserTokenAuth userWithoutPassword = userRepository.findUserTokenAuthById(accessTokenProvider.getUserId(token))
                        .orElseThrow(() -> new UserNotFoundException("User from token not found"));

                CustomUserDetails customUserDetails = new CustomUserDetails(userWithoutPassword.id(), userWithoutPassword.email(), null);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(customUserDetails,null, List.of());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtException | IllegalArgumentException | UserNotFoundException ignored) {

            }
        }

        filterChain.doFilter(request, response);
    }
}