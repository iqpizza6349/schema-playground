package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TableUpdateServiceTest {

    private lateinit var tableRepository: FakeTableRepository
    private lateinit var service: TableUpdateService

    @BeforeEach
    fun setUp() {
        tableRepository = FakeTableRepository()
        service = TableUpdateService(tableRepository, tableRepository)
    }

    @Nested
    @DisplayName("정상 업데이트")
    inner class SuccessfulUpdateTest {

        @Test
        @DisplayName("테이블 정보를 업데이트한다")
        fun updatesTableSuccessfully() {
            val originalTable = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            val updatedTable = originalTable.copy(
                name = "customers",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false),
                    TestFixtures.createColumn("name", LogicalType.STRING, length = 100)
                )
            )

            val result = service.update(updatedTable)

            assertThat(result.id).isEqualTo(originalTable.id)
            assertThat(result.name).isEqualTo("customers")
            assertThat(result.columns).hasSize(2)
        }

        @Test
        @DisplayName("같은 이름으로 업데이트해도 예외 없음 (자기 자신)")
        fun allowsUpdateWithSameName() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            val updatedTable = table.copy(
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG)
                )
            )

            val result = service.update(updatedTable)

            assertThat(result.name).isEqualTo("users")
            assertThat(result.columns).hasSize(1)
        }

        @Test
        @DisplayName("컬럼 추가 업데이트")
        fun updatesWithNewColumns() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(
                    projectId = 1L,
                    name = "users",
                    columns = listOf(
                        TestFixtures.createColumn("id", LogicalType.LONG)
                    )
                )
            )

            val updatedTable = table.copy(
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG),
                    TestFixtures.createColumn("name", LogicalType.STRING),
                    TestFixtures.createColumn("email", LogicalType.STRING)
                )
            )

            val result = service.update(updatedTable)

            assertThat(result.columns).hasSize(3)
        }

        @Test
        @DisplayName("Primary Key 업데이트")
        fun updatesWithPrimaryKey() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            val updatedTable = table.copy(
                primaryKey = TestFixtures.createPrimaryKey("id")
            )

            val result = service.update(updatedTable)

            assertThat(result.primaryKey).isNotNull
            assertThat(result.primaryKey?.columnNames).containsExactly("id")
        }

        @Test
        @DisplayName("인덱스 업데이트")
        fun updatesWithIndexes() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            val updatedTable = table.copy(
                indexes = listOf(
                    TestFixtures.createIndex("idx_name", listOf("name")),
                    TestFixtures.createIndex("idx_email", listOf("email"), unique = true)
                )
            )

            val result = service.update(updatedTable)

            assertThat(result.indexes).hasSize(2)
        }
    }

    @Nested
    @DisplayName("ID 검증")
    inner class IdValidationTest {

        @Test
        @DisplayName("ID가 null이면 예외 발생")
        fun throwsExceptionForNullId() {
            val tableWithoutId = TestFixtures.createTable(projectId = 1L, name = "users")

            assertThatThrownBy { service.update(tableWithoutId) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Table ID is required for update")
        }
    }

    @Nested
    @DisplayName("테이블 존재 여부 검증")
    inner class TableExistsValidationTest {

        @Test
        @DisplayName("존재하지 않는 테이블 업데이트 시 예외 발생")
        fun throwsExceptionForNonExistentTable() {
            val table = TestFixtures.createTable(id = 999L, projectId = 1L, name = "users")

            assertThatThrownBy { service.update(table) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Table not found: 999")
        }
    }

    @Nested
    @DisplayName("중복 이름 검증")
    inner class DuplicateNameValidationTest {

        @Test
        @DisplayName("같은 프로젝트 내 다른 테이블의 이름으로 변경 시 예외 발생")
        fun throwsExceptionForDuplicateName() {
            val table1 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            val table2 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "orders")
            )

            val updatedTable = table2.copy(name = "users")

            assertThatThrownBy { service.update(updatedTable) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Table name already exists: users")
        }

        @Test
        @DisplayName("다른 프로젝트의 테이블 이름으로는 변경 가능")
        fun allowsNameFromDifferentProject() {
            tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            val table2 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 2L, name = "orders")
            )

            val updatedTable = table2.copy(name = "users")

            val result = service.update(updatedTable)

            assertThat(result.name).isEqualTo("users")
        }
    }
}
