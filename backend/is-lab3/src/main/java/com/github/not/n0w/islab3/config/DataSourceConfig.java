package com.github.not.n0w.islab3.config;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class DataSourceConfig {

    @Bean(destroyMethod = "close")
    public BasicDataSource dataSource(
            @Value("${DATABASE_URL}") String url,
            @Value("${DATABASE_USERNAME}") String username,
            @Value("${DATABASE_PASSWORD}") String password) {

        BasicDataSource ds = new BasicDataSource();

        ds.setDriverClassName("org.postgresql.Driver");
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);

        ds.setInitialSize(5);
        ds.setMaxTotal(20);
        ds.setMaxIdle(10);
        ds.setMaxWait(Duration.ofSeconds(10));

        return ds;
    }
}