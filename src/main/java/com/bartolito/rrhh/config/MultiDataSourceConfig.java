package com.bartolito.rrhh.config;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class MultiDataSourceConfig {

    // ========== SIGOLD (PRINCIPAL) ==========
    @Bean(name = "sigoldDataSource")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.sigold")
    public DataSource sigoldDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "sigoldJdbcTemplate")
    @Primary
    public JdbcTemplate sigoldJdbcTemplate(
            @Qualifier("sigoldDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }

    // ========== WDMS ==========
    @Bean(name = "wdmsDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.wdms")
    public DataSource wdmsDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "wdmsJdbcTemplate")
    public JdbcTemplate wdmsJdbcTemplate(
            @Qualifier("wdmsDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }


    // ========== LOLFAR ==========
    @Bean(name = "lolfarDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.lolfar")
    public DataSource lolfarDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "lolfarJdbcTemplate")
    public JdbcTemplate lolfarJdbcTemplate(
            @Qualifier("lolfarDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }

    // ========== ERH ==========
    @Bean(name = "erhDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.erh")
    public DataSource erhDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "erhJdbcTemplate")
    public JdbcTemplate erhJdbcTemplate(
            @Qualifier("erhDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }
    // ========== ERH_DES - PRECONTABILIZACION ==========
    @Bean(name = "erhDesDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.erhdes")
    public DataSource erhDesDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "erhDesJdbcTemplate")
    public JdbcTemplate erhDesJdbcTemplate(
            @Qualifier("erhDesDataSource") DataSource ds) {

        JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
        jdbcTemplate.setQueryTimeout(60);

        return jdbcTemplate;
    }

}