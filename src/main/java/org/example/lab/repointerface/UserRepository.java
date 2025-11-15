package org.example.lab.repointerface;

import org.example.lab.entities.User;
import reactor.core.publisher.Mono;

public interface UserRepository {
    Mono<User> save(User user);
    Mono<User> findById(String id);
    Mono<Void> deleteById(String id);
    Mono<User> updateUserAgentById(User user, String userAgent);
}
