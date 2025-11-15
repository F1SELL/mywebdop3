package org.example.lab.repository;

import io.r2dbc.spi.Connection;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.Row;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.example.lab.ApplicationService;
import org.example.lab.entities.Point;
import org.example.lab.repointerface.PointRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@ApplicationScoped
public class PointRepositoryImpl implements PointRepository {

    private ConnectionFactory cf;

    @Inject
    private ApplicationService applicationService;

    @PostConstruct
    public void init(){
        this.cf = applicationService.getCf();
    }

    @Override
    public Flux<Point> findByUserId(String userId){
        return Flux.usingWhen(cf.create(),
                conn -> Flux.from(conn.createStatement("SELECT * FROM results WHERE user_id = $1")
                        .bind("$1", userId)
                        .execute())
                        .flatMap(result -> result.map((row, md) -> mapRow(row))),
                Connection::close,
                (conn, error) -> {
                log.error("Error closing connection", error);
                return Mono.empty();
                },
                Connection::close
                );
    }

    @Override
    public Mono<Point> save(Point point) {
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement(
                                        "INSERT INTO results (x, y, r, hit, request_time, execution_time, user_id) VALUES ($1, $2, $3, $4, $5, $6, $7)")
                                .bind("$1", point.getX())
                                .bind("$2", point.getY())
                                .bind("$3", point.getR())
                                .bind("$4", point.getHit())
                                .bind("$5", point.getCurrentTime())
                                .bind("$6", point.getExecutionTime())
                                .bind("$7", point.getUserId())
                                .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated())) // важно!
                        .filter(rows -> rows > 0)
                        .switchIfEmpty(Mono.error(new RuntimeException("Insert failed: no rows inserted")))
                        .thenReturn(point),
                Connection::close,
                (conn, error) -> {
                    log.error("Ошибка при закрытии соединения", error);
                    return Mono.empty();
                },
                Connection::close
        );
    }

    @Override
    public Mono<Void> deleteById(Long id){
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement("DELETE FROM results WHERE id = $1")
                        .bind("$1", id)
                        .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()))
                        .filter(rowsUpdated -> rowsUpdated>0)
                        .switchIfEmpty(Mono.error(new RuntimeException("Point not found")))
                        .then(),
                Connection::close,
                (conn, error) -> {
                    log.error("Error closing connection", error);
                    return Mono.empty();
                },
                Connection::close
                );
    }

    private Point mapRow(Row row){
        Point p = new Point();
        p.setX(row.get("x", BigDecimal.class));
        p.setY(row.get("y", BigDecimal.class));
        p.setR(row.get("r", Float.class));
        p.setHit(row.get("hit", Boolean.class));
        p.setCurrentTime(row.get("request_time", LocalDateTime.class));
        p.setExecutionTime(row.get("execution_time", Long.class));
        p.setUserId(row.get("user_id", String.class));
        return p;
    }

}
