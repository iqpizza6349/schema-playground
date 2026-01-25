package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.fake.FakeProjectRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ProjectRetrieveServiceTest {

    private lateinit var projectRepository: FakeProjectRepository
    private lateinit var service: ProjectRetrieveService

    @BeforeEach
    fun setUp() {
        projectRepository = FakeProjectRepository()
        service = ProjectRetrieveService(projectRepository)
    }

    @Nested
    @DisplayName("retrieveProject - ID로 조회")
    inner class RetrieveByIdTest {

        @Test
        @DisplayName("존재하는 프로젝트를 ID로 조회한다")
        fun retrievesExistingProject() {
            val project = projectRepository.addProject(
                TestFixtures.createProject(name = "my_project", targetDialect = DatabaseDialect.H2)
            )

            val result = service.retrieveProject(project.id!!)

            assertThat(result.id).isEqualTo(project.id)
            assertThat(result.name).isEqualTo("my_project")
            assertThat(result.targetDialect).isEqualTo(DatabaseDialect.H2)
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회하면 예외 발생")
        fun throwsExceptionForNonExistentId() {
            assertThatThrownBy { service.retrieveProject(999L) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Project with id 999 does not exist")
        }

        @Test
        @DisplayName("여러 프로젝트 중 특정 프로젝트를 조회한다")
        fun retrievesSpecificProjectAmongMany() {
            val project1 = projectRepository.addProject(
                TestFixtures.createProject(name = "project1")
            )
            val project2 = projectRepository.addProject(
                TestFixtures.createProject(name = "project2")
            )
            val project3 = projectRepository.addProject(
                TestFixtures.createProject(name = "project3")
            )

            val result = service.retrieveProject(project2.id!!)

            assertThat(result.id).isEqualTo(project2.id)
            assertThat(result.name).isEqualTo("project2")
        }
    }

    @Nested
    @DisplayName("retrieveByName - 이름으로 조회")
    inner class RetrieveByNameTest {

        @Test
        @DisplayName("존재하는 프로젝트를 이름으로 조회한다")
        fun retrievesExistingProjectByName() {
            projectRepository.addProject(
                TestFixtures.createProject(name = "unique_project", targetDialect = DatabaseDialect.POSTGRESQL)
            )

            val result = service.retrieveByName("unique_project")

            assertThat(result.name).isEqualTo("unique_project")
            assertThat(result.targetDialect).isEqualTo(DatabaseDialect.POSTGRESQL)
        }

        @Test
        @DisplayName("존재하지 않는 이름으로 조회하면 예외 발생")
        fun throwsExceptionForNonExistentName() {
            assertThatThrownBy { service.retrieveByName("non_existent") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Project with name: non_existent does not exist")
        }

        @Test
        @DisplayName("이름은 대소문자를 구분한다")
        fun nameIsCaseSensitive() {
            projectRepository.addProject(
                TestFixtures.createProject(name = "MyProject")
            )

            assertThatThrownBy { service.retrieveByName("myproject") }
                .isInstanceOf(IllegalArgumentException::class.java)
        }

        @Test
        @DisplayName("여러 프로젝트 중 이름으로 특정 프로젝트를 조회한다")
        fun retrievesSpecificProjectByNameAmongMany() {
            projectRepository.addProject(TestFixtures.createProject(name = "alpha"))
            projectRepository.addProject(TestFixtures.createProject(name = "beta"))
            projectRepository.addProject(TestFixtures.createProject(name = "gamma"))

            val result = service.retrieveByName("beta")

            assertThat(result.name).isEqualTo("beta")
        }
    }
}
