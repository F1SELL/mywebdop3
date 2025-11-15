package org.example.lab.repointerface;

import org.example.lab.entities.Point;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PointRepository {
    Flux<Point> findByUserId(String userId);
    Mono<Point> save(Point point);
    Mono<Void> deleteById(Long id);
}
