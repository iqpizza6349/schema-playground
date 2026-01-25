package io.iqpizza6349.schemaplayground.sandbox.application

import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service

@Service
class SandboxSchemaService(
    @param:Qualifier("sandboxJdbcTemplate")
    private val sandboxJdbcTemplate: NamedParameterJdbcTemplate,
    ddlGeneratorFactory: DDLGeneratorFactory
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    // Sandbox는 항상 H2 사용
    private val ddlGenerator = ddlGeneratorFactory.getGenerator(DatabaseDialect.H2)

    /**
     * 프로젝트용 스키마 생성
     * @param projectName 프로젝트 이름 (스키마명으로 사용)
     */
    fun createSchema(projectName: String) {
        val schemaName = sanitizeSchemaName(projectName)

        if (schemaExistsInternal(schemaName)) {
            logger.debug("Schema '{}' already exists, skipping creation", schemaName)
            return
        }

        val createSchemaDdl = ddlGenerator.generateCreateSchema(schemaName)
        val setSchemaDdl = ddlGenerator.generateSetSchema(schemaName)

        sandboxJdbcTemplate.jdbcTemplate.execute(createSchemaDdl)
        sandboxJdbcTemplate.jdbcTemplate.execute(setSchemaDdl)

        logger.info("Created sandbox schema: {}", schemaName)
    }

    /**
     * 프로젝트용 스키마 삭제 (CASCADE로 하위 테이블 모두 삭제)
     * @param projectName 프로젝트 이름
     */
    fun dropSchema(projectName: String) {
        val schemaName = sanitizeSchemaName(projectName)

        if (!schemaExistsInternal(schemaName)) {
            logger.debug("Schema '{}' does not exist, skipping drop", schemaName)
            return
        }

        val ddl = ddlGenerator.generateDropSchema(schemaName)
        sandboxJdbcTemplate.jdbcTemplate.execute(ddl)

        logger.info("Dropped sandbox schema: {}", schemaName)
    }

    /**
     * 스키마 존재 여부 확인 (프로젝트 이름으로 확인)
     */
    fun schemaExists(projectName: String): Boolean {
        val schemaName = sanitizeSchemaName(projectName)
        return schemaExistsInternal(schemaName)
    }

    /**
     * 스키마 존재 여부 확인 (이미 sanitize된 스키마 이름으로 확인)
     */
    private fun schemaExistsInternal(schemaName: String): Boolean {
        val sql = """
            SELECT COUNT(*) FROM INFORMATION_SCHEMA.SCHEMATA
            WHERE SCHEMA_NAME = :schemaName
        """.trimIndent()
        val count = sandboxJdbcTemplate.queryForObject(
            sql,
            mapOf("schemaName" to schemaName.uppercase()),
            Int::class.java
        )
        return (count ?: 0) > 0
    }

    /**
     * 프로젝트 이름을 안전한 스키마 이름으로 변환
     * - 특수문자 제거
     * - 공백을 언더스코어로 변환
     * - 소문자로 통일
     */
    fun sanitizeSchemaName(projectName: String): String {
        return projectName
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .ifEmpty { "default_schema" }
    }
}
