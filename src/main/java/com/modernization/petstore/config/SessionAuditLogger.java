package com.modernization.petstore.config;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class SessionAuditLogger implements HttpSessionListener {

    private static final Logger log = LoggerFactory.getLogger(SessionAuditLogger.class);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        log.info("[SESSION CREATED] sessionId={}", se.getSession().getId());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        log.info("[SESSION DESTROYED] sessionId={}", se.getSession().getId());
    }

    @EventListener
    public void onLoginSuccess(InteractiveAuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        log.info("[USER AUTHENTICATED] username={}", username);
    }

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        String username = event.getAuthentication().getName();
        log.info("[USER LOGGED OUT] username={}", username);
    }
}