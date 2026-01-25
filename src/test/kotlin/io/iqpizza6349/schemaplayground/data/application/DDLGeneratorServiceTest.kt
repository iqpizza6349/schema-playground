package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.component.DDLGeneratorFactory
import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fake.FakeProjectRepository
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class DDLGeneratorServiceTest {

    private lateinit var tableRepository: FakeTableRepository
    private lateinit var projectRepository: FakeProjectRepository
    private lateinit var factory: DDLGeneratorFactory
    private lateinit var service: DDLGeneratorService

    @BeforeEach
    fun setUp() {
        tableRepository = FakeTableRepository()
        projectRepository = FakeProjectRepository()
        factory = DDLGeneratorFactory()
        service = DDLGeneratorService(factory, tableRepository, projectRepository)
    }

    @Nested
    @DisplayName("generateDDL - 단일 테이블 DDL 생성")
    inner class GenerateDDLTest {

        @Test
        @DisplayName("테이블 DDL을 생성한다")
        fun generatesTableDDL() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = 1L,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG, nullable = false),
                        TestFixtures.createColumn("name", LogicalType.STRING, length = 100)
                    ),
                    primaryKey = TestFixtures.createPrimaryKey("id")
                )
            )

            val ddl = service.generateDDL(table.id!!, DatabaseDialect.H2)

            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS users")
            assertThat(ddl).contains("id BIGINT NOT NULL")
            assertThat(ddl).contains("name VARCHAR(100)")
            assertThat(ddl).contains("CONSTRAINT users_PK PRIMARY KEY (id)")
        }

        @Test
        @DisplayName("인덱스가 포함된 DDL을 생성한다")
        fun generatesDDLWithIndexes() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = 1L,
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

            val ddl = service.generateDDL(table.id!!, DatabaseDialect.H2)

            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS users")
            assertThat(ddl).contains("CREATE  INDEX idx_name ON users (name)")
        }

        @Test
        @DisplayName("PostgreSQL dialect로 DDL을 생성한다")
        fun generatesDDLForPostgreSQL() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = 1L,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG),
                        TestFixtures.createColumn("description", LogicalType.STRING, length = null) // no length
                    )
                )
            )

            val ddl = service.generateDDL(table.id!!, DatabaseDialect.POSTGRESQL)

            assertThat(ddl).contains("description TEXT") // PostgreSQL uses TEXT for STRING without length
        }

        @Test
        @DisplayName("존재하지 않는 테이블 ID로 DDL 생성 시 예외 발생")
        fun throwsExceptionForNonExistentTable() {
            assertThatThrownBy { service.generateDDL(999L, DatabaseDialect.H2) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("Table with ID 999 not found")
        }
    }

    @Nested
    @DisplayName("generateDDLForProject - 프로젝트 전체 DDL 생성")
    inner class GenerateDDLForProjectTest {

        @Test
        @DisplayName("프로젝트의 모든 테이블에 대한 DDL을 생성한다")
        fun generatesDDLForAllTables() {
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

            val ddl = service.generateDDLForProject(project.id!!, DatabaseDialect.H2)

            assertThat(ddl).contains("DDL for project: test_project")
            assertThat(ddl).contains("Table: users")
            assertThat(ddl).contains("Table: orders")
            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS users")
            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS orders")
        }

        @Test
        @DisplayName("테이블이 없으면 주석만 반환한다")
        fun returnsCommentOnlyWhenNoTables() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "empty_project")
            )

            val ddl = service.generateDDLForProject(project.id!!, DatabaseDialect.H2)

            assertThat(ddl).isEqualTo("-- No tables defined in this project")
        }

        @Test
        @DisplayName("존재하지 않는 프로젝트 ID로 DDL 생성 시 예외 발생")
        fun throwsExceptionForNonExistentProject() {
            assertThatThrownBy { service.generateDDLForProject(999L, DatabaseDialect.H2) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("Project with ID 999 not found")
        }

        @Test
        @DisplayName("프로젝트 DDL에 대상 dialect 정보가 포함된다")
        fun includesTargetDialectInfo() {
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

            val ddl = service.generateDDLForProject(project.id!!, DatabaseDialect.POSTGRESQL)

            assertThat(ddl).contains("Target dialect: POSTGRESQL")
        }

        @Test
        @DisplayName("인덱스가 있는 테이블의 DDL도 생성된다")
        fun generatesDDLWithIndexesForProject() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )
            tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = project.id!!,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG),
                        TestFixtures.createColumn("email", LogicalType.STRING, length = 255)
                    ),
                    indexes = listOf(
                        TestFixtures.createIndex("idx_email", listOf("email"))
                    )
                )
            )

            val ddl = service.generateDDLForProject(project.id!!, DatabaseDialect.H2)

            assertThat(ddl).contains("CREATE  INDEX idx_email ON users (email)")
        }
    }
}
