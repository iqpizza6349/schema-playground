package io.iqpizza6349.schemaplayground.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.JdbcTemplate
import javax.sql.DataSource
import org.h2.tools.Server

@Configuration
class DataSourceConfig {

    @Primary
    @Bean(name = ["metadataDataSource"])
    @ConfigurationProperties(prefix = "spring.datasource.metadata")
    fun metadataDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Bean(name = ["sandboxDataSource"])
    @ConfigurationProperties(prefix = "spring.datasource.sandbox")
    fun sandboxDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Bean(name = ["metadataJdbcTemplate"])
    fun metadataJdbcTemplate(
        @Qualifier("metadataDataSource") dataSource: DataSource
    ): JdbcTemplate {
        return JdbcTemplate(dataSource)
    }

    @Bean(name = ["sandboxJdbcTemplate"])
    fun sandboxJdbcTemplate(
        @Qualifier("sandboxDataSource") dataSource: DataSource
    ): JdbcTemplate {
        return JdbcTemplate(dataSource)
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    fun metadataServer(): Server {
        return Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092")
    }
}