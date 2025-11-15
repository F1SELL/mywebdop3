package org.example.lab.beans;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.example.lab.entities.Point;
import org.example.lab.repository.PointRepositoryImpl;
import org.example.lab.tools.Answer;
import org.example.lab.tools.Params;
import org.primefaces.PrimeFaces;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Named
@SessionScoped
@Slf4j
public class PointBeanReactive implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Set<Float> validRValues = Set.of(1.0f, 1.5f, 2.0f, 2.5f, 3.0f);
    private final Set<Double> validXValues = Set.of(-5.0, -4.0, -3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0);

    @Inject
    private PointRepositoryImpl pointRepository;

    @Inject
    private UserBeanReactive userBean;

    @NotNull(message = "X не может быть пустым")
    private BigDecimal x;

    @NotNull(message = "Y не может быть пустым")
    private BigDecimal y;

    @NotNull(message = "R не может быть пустым")
    private Float r;

    private String lastX;
    private String lastY;
    private Float lastR;
    private boolean lastHit;
    private String status;

    public void checkPoint() {
        long startTime = System.currentTimeMillis();
        final BigDecimal localX = this.x;
        final BigDecimal localY = this.y;
        final Float localR = this.r;
        final AtomicReference<Point> latestPointMailbox = userBean.getLatestPointResult();

        this.status = "processing";

        userBean.getUserMono()
                .flatMap(user ->
                        validateReactive(localX, localY, localR)
                                .flatMap(params -> {
                                    boolean hit = checkHit(params.x, params.y, params.r);
                                    Point point = new Point(
                                            params.x, params.y, params.r,
                                            hit, LocalDateTime.now(),
                                            System.currentTimeMillis() - startTime,
                                            user.getId()
                                    );
                                    return pointRepository.save(point);
                                })
                )
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        savedPoint -> {
                            latestPointMailbox.set(savedPoint);
                            log.info("Point saved and is ready for pickup: {}", savedPoint);
                        },
                        error -> {
                            log.error("Не удалось сохранить точку: {}", error.getMessage());
                            this.status = "error";
                        }
                );
    }

    public void processAsyncResult() {
        Point latestPoint = userBean.consumeLatestPoint();

        if (latestPoint != null) {

            this.lastX = latestPoint.getX().toPlainString();
            this.lastY = latestPoint.getY().toPlainString();
            this.lastR = latestPoint.getR();
            this.lastHit = latestPoint.isHit();
            this.status = "success";

            userBean.getResultsHistory().add(latestPoint);
            //userBean.getResultsHistory().add(0, latestPoint);

            log.info("Point consumed by JSF thread. Updating UI.");
        } else {
            log.trace("Polling... No new point found in mailbox yet.");
        }
    }

    private Mono<Params> validateReactive(BigDecimal x, BigDecimal y, Float r) {
        return Mono.fromCallable(() -> {
            Params params = new Params(x, y, r);
            Answer answer = validate(params);
            if (!answer.status()) {
                throw new IllegalArgumentException(answer.message());
            }
            return params;
        }).subscribeOn(Schedulers.parallel());
    }

    private Answer validate(Params params) {
        try {
            if (params.r == null) {
                return new Answer(false, "Parameter 'r' is missing or invalid.");
            }
            if (params.x == null) {
                return new Answer(false, "Parameter 'x' is missing or invalid.");
            }
            if (params.y == null) {
                return new Answer(false, "Parameter 'y' is missing or invalid.");
            }

            boolean validX = false;
            for (Double num : validXValues) {
                if (params.x.compareTo(BigDecimal.valueOf(num)) == 0) {
                    validX = true;
                    break;
                }
            }
            if (!validX) {
                return new Answer(false, "Invalid X value. Must be one of: " + validXValues);
            }

            if (!validRValues.contains(params.r)) {
                return new Answer(false, "Invalid R value. Must be one of: " + validRValues);
            }

            if (params.y.compareTo(new BigDecimal("-3")) < 0 || params.y.compareTo(new BigDecimal("3")) > 0) {
                return new Answer(false, "Invalid Y value. Must be between -3 and 3.");
            }
            return new Answer(true, null);

        } catch (Exception ex) {
            return new Answer(false, "Ошибка валидации: " + ex.getMessage());
        }
    }

    private boolean checkHit(BigDecimal x, BigDecimal y, Float rF) {
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal r = BigDecimal.valueOf(rF);
        BigDecimal halfR = r.divide(BigDecimal.valueOf(2));

        if (x.compareTo(zero) >= 0 && x.compareTo(r) <= 0 &&
                y.compareTo(zero) >= 0 && y.compareTo(halfR) <= 0) {
            return true;
        }

        if (x.compareTo(zero) <= 0 && y.compareTo(zero) <= 0) {
            if (y.compareTo(x.subtract(halfR)) >= 0) {
                return true;
            }
        }

        if (x.compareTo(zero) >= 0 && y.compareTo(zero) <= 0) {
            BigDecimal xSquared = x.multiply(x);
            BigDecimal ySquared = y.multiply(y);
            BigDecimal rSquared = r.multiply(r);
            if (xSquared.add(ySquared).compareTo(rSquared) <= 0) {
                return true;
            }
        }
        return false;
    }

    public BigDecimal getX() { return x; }
    public void setX(BigDecimal x) { this.x = x; }
    public BigDecimal getY() { return y; }
    public void setY(BigDecimal y) { this.y = y; }
    public Float getR() { return r; }
    public void setR(Float r) { this.r = r; }
    public String getLastX() { return lastX; }
    public void setLastX(String lastX) { this.lastX = lastX; }
    public String getLastY() { return lastY; }
    public void setLastY(String lastY) { this.lastY = lastY; }
    public Float getLastR() { return lastR; }
    public void setLastR(Float lastR) { this.lastR = lastR; }
    public boolean isLastHit() { return lastHit; }
    public void setLastHit(boolean lastHit) { this.lastHit = lastHit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
