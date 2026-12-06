package fr.primspowa.feuvert.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Protège les routes du prestataire (/api/projets) par un jeton d'administration.
 * Si ADMIN_TOKEN est vide, la protection est désactivée (développement local seulement).
 * Les routes du client (/api/recette/{jeton}) restent ouvertes : le jeton du lien fait office d'accès.
 */
@Component
public class AdminTokenFilter extends OncePerRequestFilter {
    private final byte[] attendu;

    public AdminTokenFilter(@Value("${feuvert.admin-token:}") String adminToken) {
        this.attendu = adminToken.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return attendu.length == 0 || !request.getRequestURI().startsWith("/api/projets")
                || "OPTIONS".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String recu = req.getHeader("X-Admin-Token");
        boolean ok = recu != null && MessageDigest.isEqual(recu.getBytes(StandardCharsets.UTF_8), attendu);
        if (!ok) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"error\":\"Accès réservé\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
