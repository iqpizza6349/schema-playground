package io.iqpizza6349.schemaplayground.config

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.datasource.init.DataSourceInitializer
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator
import javax.sql.DataSource
import org.h2.tools.Server
import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate

@Configuration
class DataSourceConfig {

    private val logger = LoggerFactory.getLogger(javaClass)

    @Primary
    @Bean(name = ["metadataDataSource"])
    @ConfigurationProperties(prefix = "spring.datasource.metadata")
    fun metadataDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Bean
    @Profile("dev")
    fun metadataSchemaInitializer(
        @Qualifier("metadataDataSource") dataSource: DataSource
    ): DataSourceInitializer {
        return DataSourceInitializer().apply {
            setDataSource(dataSource)
            setDatabasePopulator(ResourceDatabasePopulator().apply {
                addScript(ClassPathResource("schema.sql"))
                logger.info("Initializing schema.sql")
            })
        }
    }

    @Bean(name = ["sandboxDataSource"])
    @ConfigurationProperties(prefix = "spring.datasource.sandbox")
    fun sandboxDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Primary
    @Bean(name = ["metadataJdbcTemplate"])
    fun metadataJdbcTemplate(
        @Qualifier("metadataDataSource") dataSource: DataSource
    ): NamedParameterJdbcTemplate {
        return NamedParameterJdbcTemplate(dataSource)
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