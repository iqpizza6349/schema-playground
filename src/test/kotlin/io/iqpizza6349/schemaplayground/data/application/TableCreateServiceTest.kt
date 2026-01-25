package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.fake.FakeProjectRepository
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TableCreateServiceTest {

    private lateinit var tableRepository: FakeTableRepository
    private lateinit var projectRepository: FakeProjectRepository
    private lateinit var service: TableCreateService

    @BeforeEach
    fun setUp() {
        tableRepository = FakeTableRepository()
        projectRepository = FakeProjectRepository()
        service = TableCreateService(tableRepository, tableRepository, projectRepository)
    }

    @Nested
    @DisplayName("정상 테이블 생성")
    inner class SuccessfulCreationTest {

        @Test
        @DisplayName("새 테이블을 생성한다")
        fun createsNewTable() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )

            val result = service.create(project.id!!, "users")

            assertThat(result.id).isNotNull()
            assertThat(result.projectId).isEqualTo(project.id)
            assertThat(result.name).isEqualTo("users")
        }

        @Test
        @DisplayName("생성된 테이블이 저장소에 저장된다")
        fun tableIsSavedToRepository() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )

            val created = service.create(project.id!!, "users")
            val found = tableRepository.findById(created.id!!)

            assertThat(found).isNotNull
            assertThat(found?.name).isEqualTo("users")
        }

        @Test
        @DisplayName("같은 프로젝트에 다른 이름의 테이블을 생성할 수 있다")
        fun createsDifferentTablesInSameProject() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )

            val table1 = service.create(project.id!!, "users")
            val table2 = service.create(project.id!!, "orders")

            assertThat(table1.name).isEqualTo("users")
            assertThat(table2.name).isEqualTo("orders")
            assertThat(tableRepository.findAllByProject(project.id!!)).hasSize(2)
        }

        @Test
        @DisplayName("다른 프로젝트에 같은 이름의 테이블을 생성할 수 있다")
        fun createsSameNamedTablesInDifferentProjects() {
            val project1 = projectRepository.addProject(
                TestFixtures.createProject(name = "project1")
            )
            val project2 = projectRepository.addProject(
                TestFixtures.createProject(name = "project2")
            )

            val table1 = service.create(project1.id!!, "users")
            val table2 = service.create(project2.id!!, "users")

            assertThat(table1.projectId).isEqualTo(project1.id)
            assertThat(table2.projectId).isEqualTo(project2.id)
        }
    }

    @Nested
    @DisplayName("프로젝트 존재 여부 검증")
    inner class ProjectExistsValidationTest {

        @Test
        @DisplayName("존재하지 않는 프로젝트에 테이블 생성 시 예외 발생")
        fun throwsExceptionForNonExistentProject() {
            assertThatThrownBy { service.create(999L, "users") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Project not found: 999")
        }
    }

    @Nested
    @DisplayName("테이블명 중복 검증")
    inner class DuplicateTableNameValidationTest {

        @Test
        @DisplayName("같은 프로젝트 내에 중복된 테이블명으로 생성 시 예외 발생")
        fun throwsExceptionForDuplicateTableName() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "test_project")
            )

            service.create(project.id!!, "users")

            assertThatThrownBy { service.create(project.id!!, "users") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Table already exists: users")
        }
    }
}
