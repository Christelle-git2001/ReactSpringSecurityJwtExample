package com.lacouf.rsbjwt.context;

import com.lacouf.rsbjwt.model.Enum.Saison;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class SessionInterceptor implements HandlerInterceptor {

    private final SessionContext sessionContext;

    public SessionInterceptor(SessionContext sessionContext) {
        this.sessionContext = sessionContext;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String headerSession = request.getHeader("X-Session-Cible"); // Ex: "AUTOMNE-2025"

        if (headerSession != null && headerSession.contains("-")) {
            String[] parts = headerSession.split("-");
            try {
                Saison saison = Saison.valueOf(parts[0].toUpperCase());
                int annee = Integer.parseInt(parts[1]);
                sessionContext.setSessionCible(saison, annee);
            } catch (Exception e) {
                log.warn("En-tête de session invalide: {}", headerSession, e);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        sessionContext.clear();
    }
}