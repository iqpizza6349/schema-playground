package io.iqpizza6349.schemaplayground.integration

import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.sandbox.application.SandboxSchemaService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource

class SandboxSchemaServiceIntegrationTest {

    private lateinit var jdbcTemplate: JdbcTemplate
    private lateinit var service: SandboxSchemaService
    private val createdSchemas = mutableListOf<String>()

    @BeforeEach
    fun setUp() {
        val dataSource = DriverManagerDataSource().apply {
            setDriverClassName("org.h2.Driver")
            url = "jdbc:h2:mem:sandbox_test_${System.currentTimeMillis()};DB_CLOSE_DELAY=-1"
            username = "sa"
            password = ""
        }
        jdbcTemplate = JdbcTemplate(dataSource)
        val ddlGeneratorFactory = DDLGeneratorFactory()
        service = SandboxSchemaService(jdbcTemplate, ddlGeneratorFactory)
    }

    @AfterEach
    fun tearDown() {
        createdSchemas.forEach { schemaName ->
            try {
                jdbcTemplate.execute("DROP SCHEMA IF EXISTS $schemaName CASCADE")
            } catch (e: Exception) {
                // Ignore
            }
        }
        createdSchemas.clear()
    }

    private fun trackSchema(projectName: String) {
        val schemaName = projectName.lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .ifEmpty { "default_schema" }
        createdSchemas.add(schemaName)
    }

    @Nested
    @DisplayName("createSchema - 스키마 생성")
    inner class CreateSchemaTest {

        @Test
        @DisplayName("새 스키마를 생성한다")
        fun createsNewSchema() {
            val projectName = "test_project"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(service.schemaExists(projectName)).isTrue()
        }

        @Test
        @DisplayName("이미 존재하는 스키마 생성 시 에러 없이 무시")
        fun ignoresExistingSchema() {
            val projectName = "test_project"
            trackSchema(projectName)

            service.createSchema(projectName)
            service.createSchema(projectName) // 두 번째 호출

            assertThat(service.schemaExists(projectName)).isTrue()
        }

        @Test
        @DisplayName("특수문자가 포함된 프로젝트 이름도 처리")
        fun handleSpecialCharactersInProjectName() {
            val projectName = "My Project @2024!"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(service.schemaExists(projectName)).isTrue()
        }

        @Test
        @DisplayName("공백이 포함된 프로젝트 이름도 처리")
        fun handleSpacesInProjectName() {
            val projectName = "my test project"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(service.schemaExists(projectName)).isTrue()
        }
    }

    @Nested
    @DisplayName("dropSchema - 스키마 삭제")
    inner class DropSchemaTest {

        @Test
        @DisplayName("존재하는 스키마를 삭제한다")
        fun dropsExistingSchema() {
            val projectName = "test_project"
            trackSchema(projectName)
            service.createSchema(projectName)
            assertThat(service.schemaExists(projectName)).isTrue()

            service.dropSchema(projectName)

            assertThat(service.schemaExists(projectName)).isFalse()
            createdSchemas.remove("test_project")
        }

        @Test
        @DisplayName("존재하지 않는 스키마 삭제 시 에러 없이 무시")
        fun ignoresNonExistentSchema() {
            val projectName = "non_existent"

            service.dropSchema(projectName) // 에러 없이 실행

            assertThat(service.schemaExists(projectName)).isFalse()
        }

        @Test
        @DisplayName("스키마 내 테이블도 함께 삭제 (CASCADE)")
        fun dropsTablesWithSchema() {
            val projectName = "test_project"
            trackSchema(projectName)
            service.createSchema(projectName)

            // 스키마에 테이블 생성
            jdbcTemplate.execute("SET SCHEMA test_project")
            jdbcTemplate.execute("CREATE TABLE users (id BIGINT PRIMARY KEY, name VARCHAR(100))")

            service.dropSchema(projectName)

            assertThat(service.schemaExists(projectName)).isFalse()
            createdSchemas.remove("test_project")
        }
    }

    @Nested
    @DisplayName("schemaExists - 스키마 존재 확인")
    inner class SchemaExistsTest {

        @Test
        @DisplayName("존재하는 스키마는 true 반환")
        fun returnsTrueForExistingSchema() {
            val projectName = "test_project"
            trackSchema(projectName)
            service.createSchema(projectName)

            assertThat(service.schemaExists(projectName)).isTrue()
        }

        @Test
        @DisplayName("존재하지 않는 스키마는 false 반환")
        fun returnsFalseForNonExistentSchema() {
            assertThat(service.schemaExists("non_existent")).isFalse()
        }

        @Test
        @DisplayName("대소문자 무관하게 존재 확인 (H2는 대소문자 무시)")
        fun caseInsensitiveCheck() {
            val projectName = "Test_Project"
            trackSchema(projectName)
            service.createSchema(projectName)

            assertThat(service.schemaExists("test_project")).isTrue()
            assertThat(service.schemaExists("TEST_PROJECT")).isTrue()
        }
    }

    @Nested
    @DisplayName("스키마 이름 Sanitization")
    inner class SchemaSanitizationTest {

        @Test
        @DisplayName("대문자를 소문자로 변환")
        fun convertsToLowercase() {
            val projectName = "MyProject"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(schemaExistsDirectly("myproject")).isTrue()
        }

        @Test
        @DisplayName("특수문자를 언더스코어로 변환")
        fun convertsSpecialCharsToUnderscore() {
            val projectName = "my-project@test"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(schemaExistsDirectly("my_project_test")).isTrue()
        }

        @Test
        @DisplayName("연속 언더스코어를 하나로 병합")
        fun mergesConsecutiveUnderscores() {
            val projectName = "my--project__test"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(schemaExistsDirectly("my_project_test")).isTrue()
        }

        @Test
        @DisplayName("앞뒤 언더스코어 제거")
        fun trimsUnderscores() {
            val projectName = "_my_project_"
            trackSchema(projectName)

            service.createSchema(projectName)

            assertThat(schemaExistsDirectly("my_project")).isTrue()
        }

        private fun schemaExistsDirectly(schemaName: String): Boolean {
            val sql = """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.SCHEMATA
                WHERE SCHEMA_NAME = ?
            """.trimIndent()
            val count = jdbcTemplate.queryForObject(sql, Int::class.java, schemaName.uppercase())
            return (count ?: 0) > 0
        }
    }
}
