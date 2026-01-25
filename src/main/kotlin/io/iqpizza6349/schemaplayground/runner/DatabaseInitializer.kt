package io.iqpizza6349.schemaplayground.runner

import io.iqpizza6349.schemaplayground.sandbox.application.SandboxSchemaService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import javax.sql.DataSource

@Component
class DatabaseInitializer(
    @param:Qualifier("metadataDataSource") private val metadata: DataSource,
    @param:Qualifier("sandboxDataSource") private val sandbox: DataSource,
    @param:Qualifier("metadataJdbcTemplate") private val metadataJdbcTemplate: NamedParameterJdbcTemplate,
    private val sandboxSchemaService: SandboxSchemaService
) : ApplicationRunner {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments?) {
        // 1. metadata DataSource 연결 확인
        metadata.connection.use { conn ->
            logger.info("Metadata DB 연결 성공: {}", conn.metaData.url)
        }

        // 2. sandbox DataSource 연결 확인
        sandbox.connection.use { conn ->
            logger.info("Sandbox DB 연결 성공: {}", conn.metaData.url)
        }

        // 3. 기존 프로젝트들의 sandbox 스키마 마이그레이션
        migrateExistingProjectSchemas()
    }

    private fun migrateExistingProjectSchemas() {
        val projectNames = metadataJdbcTemplate.queryForList(
            "SELECT name FROM project",
            emptyMap<String, Any>(),
            String::class.java
        )

        if (projectNames.isEmpty()) {
            logger.info("No existing projects to migrate")
            return
        }

        logger.info("Migrating {} existing project(s) to sandbox schemas", projectNames.size)

        projectNames.forEach { projectName ->
            try {
                sandboxSchemaService.createSchema(projectName)
            } catch (e: Exception) {
                logger.warn("Failed to create schema for project '{}': {}", projectName, e.message)
            }
        }

        logger.info("Sandbox schema migration completed")
    }
}