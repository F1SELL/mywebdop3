package org.example.lab.beans;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.lab.entities.Point;
import org.example.lab.entities.User;
import org.example.lab.repository.PointRepositoryImpl;
import org.example.lab.repository.UserRepositoryImpl;
import reactor.core.publisher.Mono;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

@Named
@SessionScoped
@Slf4j
public class UserBeanReactive implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sessionId;
    private String userAgent;
    private transient Mono<User> userMono;

    private boolean isInitialized = false;
    private boolean historyLoaded = false;
    private final List<Point> cachedData = new CopyOnWriteArrayList<>();
    private final Queue<Point> pendingPoints = new ConcurrentLinkedQueue<>();
    private final AtomicReference<Point> latestPointResult = new AtomicReference<>();

    @Inject
    private UserRepositoryImpl userRepository;
    @Inject
    private PointRepositoryImpl pointRepository;

    public void initializeSession() {
        if (isInitialized) {
            return;
        }

        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> cookieMap = externalContext.getRequestCookieMap();
        Cookie sessionCookie = (Cookie) cookieMap.get("userId");

        if (sessionCookie != null) {
            this.sessionId = sessionCookie.getValue();
        } else {
            this.sessionId = "user_" + UUID.randomUUID();
            externalContext.addResponseCookie("userId", this.sessionId, Map.of("maxAge", 31536000, "path", "/"));
        }

        HttpServletRequest request = (HttpServletRequest) externalContext.getRequest();
        this.userAgent = request.getHeader("User-Agent");

        this.userMono = findOrCreateUser().cache();
        isInitialized = true;
    }

    private Mono<User> findOrCreateUser() {
        return userRepository.findById(this.sessionId)
                .switchIfEmpty(Mono.defer(() -> {
                    User newUser = new User();
                    newUser.setId(this.sessionId);
                    newUser.setUserAgent(this.userAgent != null ? this.userAgent : "unknown");
                    return userRepository.save(newUser);
                }));
    }

    public List<Point> getResultsHistory() {
        if (!historyLoaded) {
            if (userMono == null) {
                return this.cachedData;
            }
            try {
                userMono
                        .flatMapMany(user -> pointRepository.findByUserId(user.getId()))
                        .doOnNext(this.cachedData::add)
                        .blockLast();
                historyLoaded = true;
                log.info("История успешно загружена. Найдено {} записей.", cachedData.size());
            } catch (Exception e) {
                log.error("Произошла ошибка при загрузке истории точек", e);
            }
        }
        return this.cachedData;
    }

    public Point consumeLatestPoint() {
        return latestPointResult.getAndSet(null);
    }

    public String getSessionId() {
        return sessionId;
    }

    public Mono<User> getUserMono() {
        return userMono;
    }

    public Queue<Point> getPendingPoints() {
        return pendingPoints;
    }

    public AtomicReference<Point> getLatestPointResult() {
        return latestPointResult;
    }

}