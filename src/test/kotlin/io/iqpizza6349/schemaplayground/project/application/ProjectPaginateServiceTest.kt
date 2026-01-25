package io.iqpizza6349.schemaplayground.project.application

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort
import io.iqpizza6349.schemaplayground.fake.FakeProjectRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ProjectPaginateServiceTest {

    private lateinit var projectRepository: FakeProjectRepository
    private lateinit var service: ProjectPaginateService

    @BeforeEach
    fun setUp() {
        projectRepository = FakeProjectRepository()
        service = ProjectPaginateService(projectRepository)
    }

    @Nested
    @DisplayName("빈 결과")
    inner class EmptyResultTest {

        @Test
        @DisplayName("프로젝트가 없으면 빈 Page 반환")
        fun returnsEmptyPageWhenNoProjects() {
            val result = service.paginate(PageRequest.first())

            assertThat(result.content).isEmpty()
            assertThat(result.totalElements).isEqualTo(0)
            assertThat(result.totalPages).isEqualTo(0)
            assertThat(result.isEmpty).isTrue()
        }
    }

    @Nested
    @DisplayName("페이지네이션 동작")
    inner class PaginationTest {

        @Test
        @DisplayName("첫 페이지 조회")
        fun returnsFirstPage() {
            repeat(25) { i ->
                projectRepository.addProject(
                    TestFixtures.createProject(name = "project_$i")
                )
            }

            val result = service.paginate(PageRequest(0, 10))

            assertThat(result.content).hasSize(10)
            assertThat(result.totalElements).isEqualTo(25)
            assertThat(result.totalPages).isEqualTo(3)
            assertThat(result.number).isEqualTo(0)
            assertThat(result.isFirst).isTrue()
            assertThat(result.hasNext).isTrue()
        }

        @Test
        @DisplayName("중간 페이지 조회")
        fun returnsMiddlePage() {
            repeat(25) { i ->
                projectRepository.addProject(
                    TestFixtures.createProject(name = "project_$i")
                )
            }

            val result = service.paginate(PageRequest(1, 10))

            assertThat(result.content).hasSize(10)
            assertThat(result.number).isEqualTo(1)
            assertThat(result.isFirst).isFalse()
            assertThat(result.isLast).isFalse()
            assertThat(result.hasNext).isTrue()
            assertThat(result.hasPrevious).isTrue()
        }

        @Test
        @DisplayName("마지막 페이지 조회")
        fun returnsLastPage() {
            repeat(25) { i ->
                projectRepository.addProject(
                    TestFixtures.createProject(name = "project_$i")
                )
            }

            val result = service.paginate(PageRequest(2, 10))

            assertThat(result.content).hasSize(5) // 남은 5개
            assertThat(result.number).isEqualTo(2)
            assertThat(result.isLast).isTrue()
            assertThat(result.hasNext).isFalse()
        }

        @Test
        @DisplayName("전체 데이터가 페이지 크기보다 작은 경우")
        fun returnsAllWhenLessThanPageSize() {
            repeat(5) { i ->
                projectRepository.addProject(
                    TestFixtures.createProject(name = "project_$i")
                )
            }

            val result = service.paginate(PageRequest(0, 10))

            assertThat(result.content).hasSize(5)
            assertThat(result.totalElements).isEqualTo(5)
            assertThat(result.totalPages).isEqualTo(1)
            assertThat(result.isFirst).isTrue()
            assertThat(result.isLast).isTrue()
        }

        @Test
        @DisplayName("페이지 크기와 정확히 일치하는 경우")
        fun returnsExactlyOneFullPage() {
            repeat(10) { i ->
                projectRepository.addProject(
                    TestFixtures.createProject(name = "project_$i")
                )
            }

            val result = service.paginate(PageRequest(0, 10))

            assertThat(result.content).hasSize(10)
            assertThat(result.totalPages).isEqualTo(1)
            assertThat(result.isFirst).isTrue()
            assertThat(result.isLast).isTrue()
        }
    }

    @Nested
    @DisplayName("정렬")
    inner class SortingTest {

        @Test
        @DisplayName("이름으로 오름차순 정렬")
        fun sortsByNameAscending() {
            projectRepository.addProject(TestFixtures.createProject(name = "charlie"))
            projectRepository.addProject(TestFixtures.createProject(name = "alpha"))
            projectRepository.addProject(TestFixtures.createProject(name = "bravo"))

            val sort = Sort.by("name", Sort.Direction.ASC)
            val result = service.paginate(PageRequest.of(0, 10, sort))

            assertThat(result.content.map { it.name }).containsExactly("alpha", "bravo", "charlie")
        }

        @Test
        @DisplayName("이름으로 내림차순 정렬")
        fun sortsByNameDescending() {
            projectRepository.addProject(TestFixtures.createProject(name = "alpha"))
            projectRepository.addProject(TestFixtures.createProject(name = "charlie"))
            projectRepository.addProject(TestFixtures.createProject(name = "bravo"))

            val sort = Sort.by("name", Sort.Direction.DESC)
            val result = service.paginate(PageRequest.of(0, 10, sort))

            assertThat(result.content.map { it.name }).containsExactly("charlie", "bravo", "alpha")
        }

        @Test
        @DisplayName("ID로 정렬")
        fun sortsByIdAscending() {
            projectRepository.addProject(TestFixtures.createProject(name = "first"))
            projectRepository.addProject(TestFixtures.createProject(name = "second"))
            projectRepository.addProject(TestFixtures.createProject(name = "third"))

            val sort = Sort.by("id", Sort.Direction.ASC)
            val result = service.paginate(PageRequest.of(0, 10, sort))

            assertThat(result.content.map { it.name }).containsExactly("first", "second", "third")
        }

        @Test
        @DisplayName("ID로 내림차순 정렬")
        fun sortsByIdDescending() {
            projectRepository.addProject(TestFixtures.createProject(name = "first"))
            projectRepository.addProject(TestFixtures.createProject(name = "second"))
            projectRepository.addProject(TestFixtures.createProject(name = "third"))

            val sort = Sort.by("id", Sort.Direction.DESC)
            val result = service.paginate(PageRequest.of(0, 10, sort))

            assertThat(result.content.map { it.name }).containsExactly("third", "second", "first")
        }
    }

    @Nested
    @DisplayName("ProjectRow 반환 데이터")
    inner class ProjectRowDataTest {

        @Test
        @DisplayName("ProjectRow에 올바른 데이터가 포함됨")
        fun projectRowContainsCorrectData() {
            projectRepository.addProject(
                TestFixtures.createProject(name = "test_project", targetDialect = DatabaseDialect.POSTGRESQL)
            )

            val result = service.paginate(PageRequest.first())

            assertThat(result.content).hasSize(1)
            val row = result.content[0]
            assertThat(row.id).isNotNull()
            assertThat(row.name).isEqualTo("test_project")
            assertThat(row.targetDialect).isEqualTo("POSTGRESQL")
        }
    }
}
