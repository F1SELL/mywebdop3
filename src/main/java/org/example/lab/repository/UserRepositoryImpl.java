package org.example.lab.repository;

import io.r2dbc.spi.Connection;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.Row;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.example.lab.ApplicationService;
import org.example.lab.entities.User;
import org.example.lab.repointerface.UserRepository;
import reactor.core.publisher.Mono;

@Slf4j
@ApplicationScoped
public class UserRepositoryImpl implements UserRepository {


    private ConnectionFactory cf;

    @Inject
    private ApplicationService applicationService;

    @PostConstruct
    public void init(){
        this.cf = applicationService.getCf();
    }

    @Override
    public Mono<User> save(User user){
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement("INSERT INTO users VALUES($1, $2)")
                        .bind("$1", user.getId())
                        .bind("$2", user.getUserAgent())
                        .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()))
                        .filter(rowsUpdated -> rowsUpdated>0)
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                        .thenReturn(user),
                Connection::close,
                (conn, error) -> {
                    log.error("Error closing connection", error);
                    return Mono.empty();
                },
                Connection::close
        );
    }

    @Override
    public Mono<User> findById(String id){
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement("SELECT * FROM users WHERE id = $1")
                        .bind("$1", id)
                        .execute())
                        .flatMap(result -> Mono.from(result.map((row, md) -> mapRow(row)))),
                Connection::close,
                    (conn, error) -> {
                        log.error("Error closing connection", error);
                        return Mono.empty();
                    },
                Connection::close
                );
    }

    @Override
    public Mono<Void> deleteById(String id){
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement("DELETE FROM users WHERE id = $1")
                        .bind("$1", id)
                        .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()))
                        .filter(rowsUpdated -> rowsUpdated>0)
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                        .then(),
                Connection::close,
                (conn, error) -> {
                    log.error("Error closing connection", error);
                    return Mono.empty();
                },
                Connection::close
        );
    }

    @Override
    public Mono<User> updateUserAgentById(User user, String userAgent){
        return Mono.usingWhen(cf.create(),
                conn -> Mono.from(conn.createStatement("UPDATE users SET useragent = $1 WHERE id = $2")
                        .bind("$1", user.getId())
                        .bind("$2", userAgent)
                        .execute())
                        .flatMap(result -> Mono.from(result.getRowsUpdated()))
                        .filter(rowsUpdated -> rowsUpdated>0)
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                        .map(res -> {
                            user.setUserAgent(userAgent);
                            return user;
                        }),
                        Connection::close,
                        (conn, error) -> {
                            log.error("Error closing connection", error);
                            return Mono.empty();
                        },
                        Connection::close);
    }

    private User mapRow(Row row){
        User user = new User();
        user.setId(row.get("id", String.class));
        user.setUserAgent(row.get("useragent", String.class));
        return user;
    }

}
