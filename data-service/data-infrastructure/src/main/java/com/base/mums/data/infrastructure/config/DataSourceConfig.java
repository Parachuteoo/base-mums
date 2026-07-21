package com.base.mums.data.infrastructure.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    // -------------------------------------------------------
    // Primary: data_db (read/write, used by MyBatis-Plus)
    // -------------------------------------------------------

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource dataDataSource() {
        return dataDataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    // -------------------------------------------------------
    // Read-only: ticketing_db
    // -------------------------------------------------------

    @Bean
    @ConfigurationProperties("mums.datasource.ticketing")
    public DataSourceProperties ticketingDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("mums.datasource.ticketing.hikari")
    public DataSource ticketingDataSource() {
        return ticketingDataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public JdbcTemplate ticketingJdbcTemplate(@Qualifier("ticketingDataSource") DataSource ticketingDataSource) {
        return new JdbcTemplate(ticketingDataSource);
    }

    // -------------------------------------------------------
    // Read-only: exhibition_db
    // -------------------------------------------------------

    @Bean
    @ConfigurationProperties("mums.datasource.exhibition")
    public DataSourceProperties exhibitionDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("mums.datasource.exhibition.hikari")
    public DataSource exhibitionDataSource() {
        return exhibitionDataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public JdbcTemplate exhibitionJdbcTemplate(@Qualifier("exhibitionDataSource") DataSource exhibitionDataSource) {
        return new JdbcTemplate(exhibitionDataSource);
    }

    // -------------------------------------------------------
    // Read-only: reservation_db
    // -------------------------------------------------------

    @Bean
    @ConfigurationProperties("mums.datasource.reservation")
    public DataSourceProperties reservationDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("mums.datasource.reservation.hikari")
    public DataSource reservationDataSource() {
        return reservationDataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public JdbcTemplate reservationJdbcTemplate(@Qualifier("reservationDataSource") DataSource reservationDataSource) {
        return new JdbcTemplate(reservationDataSource);
    }

    // -------------------------------------------------------
    // Read-only: verification_db
    // -------------------------------------------------------

    @Bean
    @ConfigurationProperties("mums.datasource.verification")
    public DataSourceProperties verificationDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("mums.datasource.verification.hikari")
    public DataSource verificationDataSource() {
        return verificationDataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    public JdbcTemplate verificationJdbcTemplate(@Qualifier("verificationDataSource") DataSource verificationDataSource) {
        return new JdbcTemplate(verificationDataSource);
    }
}
