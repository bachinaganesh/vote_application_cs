package com.ganesh.voteapplication.service.impl;

import com.ganesh.voteapplication.models.Session;
import com.ganesh.voteapplication.models.User;
import com.ganesh.voteapplication.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final SessionRepository sessionRepository;
    private static final Integer SESSION_LIMIT = 2;

    public void generateNewSession(User user, String refreshToken) {
        List<Session> sessions = this.sessionRepository.findAll();
        List<Session> filteredSessions = sessions.stream().
                filter(session -> session.getUser().getEmail().equals(user.getEmail()))
                .collect(Collectors.toList());

        if(filteredSessions.size() >= SESSION_LIMIT) {
            filteredSessions.sort(Comparator.comparing(Session::getLastUsedAt));
            Session lastSession = sessions.stream().toList().getFirst();
            this.sessionRepository.delete(lastSession);
            log.info("Session has been deleted");
        }

        Session newSession = Session.builder()
                .user(user)
                .refreshToken(refreshToken)
                .lastUsedAt(LocalDateTime.now())
                .build();
        this.sessionRepository.save(newSession);
        log.info("Session has been created");
    }

    public Optional<Session> findSessionByRefreshToken(String refreshToken) {
        return this.sessionRepository.findByRefreshToken(refreshToken);
    }

    public void saveSession(Session session) {
        this.sessionRepository.save(session);
    }
    public void deleteSession(Session session) {
        this.sessionRepository.delete(session);
    }
}
