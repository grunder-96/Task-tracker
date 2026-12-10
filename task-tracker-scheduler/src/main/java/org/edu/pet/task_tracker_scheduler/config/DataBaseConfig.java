package org.edu.pet.task_tracker_scheduler.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

@Configuration
public class DataBaseConfig {

    @Bean
    @ConfigurationProperties(prefix = "app.datasource.user-tasks")
    public DataSource userTasksDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean
    @ConfigurationProperties(prefix = "app.datasource.reports")
    public DataSource reportsDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcClient userTasksJdbcClient(@Qualifier("userTasksDataSource") DataSource userTasksDataSource) {
        return  JdbcClient.create(userTasksDataSource);
    }

    @Primary
    @Bean
    public JdbcClient reportsJdbcClient(@Qualifier("reportsDataSource") DataSource reportsDataSource) {
        return  JdbcClient.create(reportsDataSource);
    }
}