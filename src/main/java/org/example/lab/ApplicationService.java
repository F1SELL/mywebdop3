package org.example.lab;

import io.r2dbc.pool.ConnectionPool;
import io.r2dbc.pool.ConnectionPoolConfiguration;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.Serializable;
import java.time.Duration;

@ApplicationScoped
public class ApplicationService implements Serializable {
    private static final long serialVersionUID = 1L;

    private ConnectionFactory pooledFactory;

    @PostConstruct
    public void init(){
        ConnectionFactory baseFactory = ConnectionFactories.get("r2dbc:postgresql://konstantinfadin@localhost:5432/konstantinfadin");

        ConnectionPoolConfiguration configuration = ConnectionPoolConfiguration.builder(baseFactory)
                .initialSize(5)
                .maxSize(20)
                .maxIdleTime(Duration.ofMinutes(10))
                .build();

        this.pooledFactory = new ConnectionPool(configuration);
    }

    public ConnectionFactory getCf() {
        return pooledFactory;
    }
}
