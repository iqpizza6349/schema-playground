package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TableRetrieveServiceTest {

    private lateinit var tableRepository: FakeTableRepository
    private lateinit var service: TableRetrieveService

    @BeforeEach
    fun setUp() {
        tableRepository = FakeTableRepository()
        service = TableRetrieveService(tableRepository)
    }

    @Nested
    @DisplayName("findById - ID로 조회")
    inner class FindByIdTest {

        @Test
        @DisplayName("존재하는 테이블을 ID로 조회한다")
        fun findsExistingTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = 1L,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG)
                    )
                )
            )

            val result = service.findById(table.id!!)

            assertThat(result.id).isEqualTo(table.id)
            assertThat(result.name).isEqualTo("users")
            assertThat(result.columns).hasSize(1)
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회하면 예외 발생")
        fun throwsExceptionForNonExistentId() {
            assertThatThrownBy { service.findById(999L) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("Table with id 999 does not exist")
        }
    }

    @Nested
    @DisplayName("getById - ID로 조회")
    inner class GetByIdTest {

        @Test
        @DisplayName("존재하는 테이블을 ID로 조회한다")
        fun getsExistingTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            val result = service.getById(table.id!!)

            assertThat(result.id).isEqualTo(table.id)
            assertThat(result.name).isEqualTo("users")
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회하면 예외 발생")
        fun throwsExceptionForNonExistentId() {
            assertThatThrownBy { service.getById(999L) }
                .isInstanceOf(NoSuchElementException::class.java)
                .hasMessageContaining("Table not found: 999")
        }
    }

    @Nested
    @DisplayName("findAllByProject - 프로젝트별 전체 조회")
    inner class FindAllByProjectTest {

        @Test
        @DisplayName("프로젝트의 모든 테이블을 조회한다")
        fun findsAllTablesForProject() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "users"))
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "orders"))
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "products"))

            val result = service.findAllByProject(1L)

            assertThat(result).hasSize(3)
            assertThat(result.map { it.name }).containsExactlyInAnyOrder("users", "orders", "products")
        }

        @Test
        @DisplayName("다른 프로젝트의 테이블은 포함하지 않는다")
        fun excludesTablesFromOtherProjects() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "users"))
            tableRepository.addTable(TestFixtures.createTable(projectId = 2L, name = "orders"))
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "products"))

            val result = service.findAllByProject(1L)

            assertThat(result).hasSize(2)
            assertThat(result.map { it.name }).containsExactlyInAnyOrder("users", "products")
        }

        @Test
        @DisplayName("테이블이 없으면 빈 리스트 반환")
        fun returnsEmptyListWhenNoTables() {
            val result = service.findAllByProject(1L)
            assertThat(result).isEmpty()
        }
    }

    @Nested
    @DisplayName("findByProjectAndName - 프로젝트+이름으로 조회")
    inner class FindByProjectAndNameTest {

        @Test
        @DisplayName("프로젝트와 이름으로 테이블을 조회한다")
        fun findsTableByProjectAndName() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "users"))
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "orders"))

            val project = TestFixtures.createProject(id = 1L, name = "test_project")
            val result = service.findByProjectAndName(project, "users")

            assertThat(result).isNotNull
            assertThat(result?.name).isEqualTo("users")
        }

        @Test
        @DisplayName("다른 프로젝트의 같은 이름 테이블은 조회되지 않음")
        fun doesNotFindTableFromOtherProject() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 2L, name = "users"))

            val project = TestFixtures.createProject(id = 1L, name = "test_project")
            val result = service.findByProjectAndName(project, "users")

            assertThat(result).isNull()
        }

        @Test
        @DisplayName("존재하지 않는 테이블은 null 반환")
        fun returnsNullForNonExistentTable() {
            val project = TestFixtures.createProject(id = 1L, name = "test_project")
            val result = service.findByProjectAndName(project, "nonexistent")

            assertThat(result).isNull()
        }
    }

    @Nested
    @DisplayName("existsByProjectIdAndName - 존재 여부 확인")
    inner class ExistsByProjectIdAndNameTest {

        @Test
        @DisplayName("테이블이 존재하면 true 반환")
        fun returnsTrueWhenExists() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 1L, name = "users"))

            val result = service.existsByProjectIdAndName(1L, "users")

            assertThat(result).isTrue()
        }

        @Test
        @DisplayName("테이블이 존재하지 않으면 false 반환")
        fun returnsFalseWhenNotExists() {
            val result = service.existsByProjectIdAndName(1L, "users")

            assertThat(result).isFalse()
        }

        @Test
        @DisplayName("다른 프로젝트의 테이블은 존재하지 않는 것으로 처리")
        fun returnsFalseForOtherProject() {
            tableRepository.addTable(TestFixtures.createTable(projectId = 2L, name = "users"))

            val result = service.existsByProjectIdAndName(1L, "users")

            assertThat(result).isFalse()
        }
    }
}
