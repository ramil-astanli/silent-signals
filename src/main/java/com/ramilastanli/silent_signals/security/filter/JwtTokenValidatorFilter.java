package com.ramilastanli.silent_signals.security.filter;

import com.ramilastanli.silent_signals.constants.ApplicationConstants;
import com.ramilastanli.silent_signals.security.model.CustomUserDetails; // Import et
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RequiredArgsConstructor
public class JwtTokenValidatorFilter extends OncePerRequestFilter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final List<String> publicPaths;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(ApplicationConstants.JWT_HEADER);

        if (null != authHeader && authHeader.startsWith("Bearer ")) {
            try {
                String jwt = authHeader.substring(7);
                Environment env = getEnvironment();

                if (null != env) {
                    String secret = env.getProperty(ApplicationConstants.JWT_SECRET_KEY,
                            ApplicationConstants.JWT_SECRET_DEFAULT_VALUE);
                    SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

                    Claims claims = Jwts.parser()
                            .verifyWith(secretKey)
                            .build()
                            .parseSignedClaims(jwt)
                            .getPayload();

                    // 1. Məlumatları claim-lərdən çəkirik
                    String email = String.valueOf(claims.get("email"));
                    String roles = String.valueOf(claims.get("roles"));
                    // ID-ni Long olaraq oxuyuruq
                    Long id = Long.valueOf(String.valueOf(claims.get("id")));

                    // 2. CustomUserDetails obyektini bərpa edirik (YENİ HİSSƏ)
                    CustomUserDetails userDetails = new CustomUserDetails(
                            id,
                            email,
                            null, // Filtr səviyyəsində şifrəyə ehtiyac yoxdur
                            AuthorityUtils.commaSeparatedStringToAuthorityList(roles)
                    );

                    // 3. Principal olaraq String yox, userDetails obyektini qoyuruq
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }

            } catch (ExpiredJwtException exception) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token vaxtı bitib. Yenidən login olun.");
                return;
            } catch (Exception exception) {
                // Xətanı loglamaq debugging üçün yaxşıdır
                logger.error("JWT Validation failed: " + exception.getMessage());
                throw new BadCredentialsException("Yanlış Token!");
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Eger path /ws-sos ile baslayirsa, bu filtri kec (ignore et)
        if (path.startsWith("/ws-sos")) {
            return true;
        }
        return publicPaths.stream().anyMatch(p -> pathMatcher.match(p, path));
    }
}