package io.iqpizza6349.schemaplayground.sandbox.application

import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fake.FakeProjectRepository
import io.iqpizza6349.schemaplayground.fake.FakeSchemaCommand
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SchemaExecutorServiceTest {

    private lateinit var schemaCommand: FakeSchemaCommand
    private lateinit var ddlGeneratorFactory: DDLGeneratorFactory
    private lateinit var projectRepository: FakeProjectRepository
    private lateinit var tableRepository: FakeTableRepository
    private lateinit var service: SchemaExecutorService

    @BeforeEach
    fun setUp() {
        schemaCommand = FakeSchemaCommand()
        ddlGeneratorFactory = DDLGeneratorFactory()
        projectRepository = FakeProjectRepository()
        tableRepository = FakeTableRepository()
        service = SchemaExecutorService(
            schemaCommand,
            ddlGeneratorFactory,
            projectRepository,
            tableRepository
        )
    }

    @Nested
    @DisplayName("executeDDL - DDL 실행")
    inner class ExecuteDDLTest {

        @Test
        @DisplayName("프로젝트의 모든 테이블에 대해 DDL을 실행한다")
        fun executesDDLForAllTables() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project", targetDialect = DatabaseDialect.H2)
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "orders",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            val result = service.executeDDL(project.id!!)

            assertThat(result).containsExactly("users", "orders")
        }

        @Test
        @DisplayName("스키마 생성 DDL이 실행된다")
        fun executesCreateSchemaDDL() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            service.executeDDL(project.id!!)

            val scripts = schemaCommand.getExecutedScripts()
            assertThat(scripts).anyMatch { it.contains("CREATE SCHEMA") }
        }

        @Test
        @DisplayName("스키마 설정 DDL이 실행된다")
        fun executesSetSchemaDDL() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            service.executeDDL(project.id!!)

            val scripts = schemaCommand.getExecutedScripts()
            assertThat(scripts).anyMatch { it.contains("SET SCHEMA") }
        }

        @Test
        @DisplayName("테이블 DROP 후 CREATE가 순서대로 실행된다")
        fun executesDropThenCreate() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            service.executeDDL(project.id!!)

            val scripts = schemaCommand.getExecutedScripts()
            val dropIndex = scripts.indexOfFirst { it.contains("DROP TABLE") && it.contains("users") }
            val createIndex = scripts.indexOfFirst { it.contains("CREATE TABLE") && it.contains("users") }

            assertThat(dropIndex).isLessThan(createIndex)
        }

        @Test
        @DisplayName("인덱스 DDL도 실행된다")
        fun executesIndexDDL() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG),
                        TestFixtures.createColumn("name", LogicalType.STRING, length = 100)
                    ),
                    indexes = listOf(
                        TestFixtures.createIndex("idx_name", listOf("name"))
                    )
                )
            )

            service.executeDDL(project.id!!)

            val scripts = schemaCommand.getExecutedScripts()
            assertThat(scripts).anyMatch { it.contains("CREATE") && it.contains("INDEX") && it.contains("idx_name") }
        }

        @Test
        @DisplayName("여러 테이블이 순서대로 생성된다")
        fun executesTablesInOrder() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "first_table",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "second_table",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            val result = service.executeDDL(project.id!!)

            assertThat(result).hasSize(2)
        }
    }

    @Nested
    @DisplayName("프로젝트 존재 여부 검증")
    inner class ProjectExistsValidationTest {

        @Test
        @DisplayName("존재하지 않는 프로젝트 ID로 실행 시 예외 발생")
        fun throwsExceptionForNonExistentProject() {
            assertThatThrownBy { service.executeDDL(999L) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("Project with id: 999")
        }
    }

    @Nested
    @DisplayName("테이블 존재 여부 검증")
    inner class TableExistsValidationTest {

        @Test
        @DisplayName("테이블이 없으면 예외 발생")
        fun throwsExceptionWhenNoTables() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "empty_project")
            )

            assertThatThrownBy { service.executeDDL(project.id!!) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("No tables defined in this project")
        }
    }

    @Nested
    @DisplayName("resetSandbox - 샌드박스 리셋")
    inner class ResetSandboxTest {

        @Test
        @DisplayName("resetSandbox은 executeDDL과 같은 결과를 반환한다")
        fun resetReturnsExecuteDDLResult() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            val result = service.resetSandbox(project.id!!)

            assertThat(result).containsExactly("users")
        }
    }

    @Nested
    @DisplayName("DDL 실행 실패 처리")
    inner class DDLExecutionFailureTest {

        @Test
        @DisplayName("DDL 실행 중 예외 발생 시 예외를 전파한다")
        fun propagatesExceptionOnDDLFailure() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            schemaCommand.setThrowException(true, "Simulated DDL execution failure")

            assertThatThrownBy { service.executeDDL(project.id!!) }
                .isInstanceOf(RuntimeException::class.java)
                .hasMessageContaining("Simulated DDL execution failure")
        }
    }

    @Nested
    @DisplayName("스키마 이름 처리")
    inner class SchemaNameHandlingTest {

        @Test
        @DisplayName("프로젝트 이름이 sanitize되어 스키마 이름으로 사용된다")
        fun sanitizesProjectNameForSchemaName() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "My-Project Test!") // special characters
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(TestFixtures.createColumn("id", LogicalType.LONG))
                )
            )

            service.executeDDL(project.id!!)

            val scripts = schemaCommand.getExecutedScripts()
            // Sanitized name should be "my_project_test"
            assertThat(scripts).anyMatch { it.contains("my_project_test") }
        }
    }
}
