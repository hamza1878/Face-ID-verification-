package pack.FaceAccess.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Laisser passer toutes les requêtes /api/faceid sans vérification JWT
        if (path.startsWith("/api/faceid/") || path.startsWith("/api/blocks/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Pour les autres endpoints, vérifier le JWT (à implémenter plus tard)
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // TODO: Valider le token JWT ici quand vous l'implémenterez
        }

        filterChain.doFilter(request, response);
    }
}