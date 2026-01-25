package io.iqpizza6349.schemaplayground.data.application

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fake.FakeColumnCommand
import io.iqpizza6349.schemaplayground.fake.FakeIndexCommand
import io.iqpizza6349.schemaplayground.fake.FakeTableRepository
import io.iqpizza6349.schemaplayground.fake.FakeUniqueConstraintCommand
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TableDeleteServiceTest {

    private lateinit var tableRepository: FakeTableRepository
    private lateinit var columnCommand: FakeColumnCommand
    private lateinit var indexCommand: FakeIndexCommand
    private lateinit var uniqueConstraintCommand: FakeUniqueConstraintCommand
    private lateinit var service: TableDeleteService

    @BeforeEach
    fun setUp() {
        tableRepository = FakeTableRepository()
        columnCommand = FakeColumnCommand()
        indexCommand = FakeIndexCommand()
        uniqueConstraintCommand = FakeUniqueConstraintCommand()
        service = TableDeleteService(
            tableRepository,
            tableRepository,
            columnCommand,
            uniqueConstraintCommand,
            indexCommand
        )
    }

    @Nested
    @DisplayName("정상 삭제")
    inner class SuccessfulDeletionTest {

        @Test
        @DisplayName("테이블을 삭제한다")
        fun deletesTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            service.delete(table.id!!)

            assertThat(tableRepository.findById(table.id!!)).isNull()
        }

        @Test
        @DisplayName("삭제 후 다른 테이블은 영향받지 않음")
        fun doesNotAffectOtherTables() {
            val table1 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            val table2 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "orders")
            )

            service.delete(table1.id!!)

            assertThat(tableRepository.findById(table1.id!!)).isNull()
            assertThat(tableRepository.findById(table2.id!!)).isNotNull
        }
    }

    @Nested
    @DisplayName("자식 요소 삭제")
    inner class ChildElementsDeletionTest {

        @Test
        @DisplayName("테이블 삭제 시 컬럼도 삭제된다")
        fun deletesColumnsWithTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            columnCommand.addColumn(table.id!!, TestFixtures.createColumn("id", LogicalType.LONG))
            columnCommand.addColumn(table.id!!, TestFixtures.createColumn("name", LogicalType.STRING))

            assertThat(columnCommand.getColumns(table.id!!)).hasSize(2)

            service.delete(table.id!!)

            assertThat(columnCommand.getColumns(table.id!!)).isEmpty()
        }

        @Test
        @DisplayName("테이블 삭제 시 인덱스도 삭제된다")
        fun deletesIndexesWithTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            indexCommand.addIndex(table.id!!, TestFixtures.createIndex("idx_name", listOf("name")))
            indexCommand.addIndex(table.id!!, TestFixtures.createIndex("idx_email", listOf("email")))

            assertThat(indexCommand.getIndexes(table.id!!)).hasSize(2)

            service.delete(table.id!!)

            assertThat(indexCommand.getIndexes(table.id!!)).isEmpty()
        }

        @Test
        @DisplayName("테이블 삭제 시 유니크 제약조건도 삭제된다")
        fun deletesUniqueConstraintsWithTable() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            uniqueConstraintCommand.addUniqueConstraint(
                table.id!!,
                TestFixtures.createUniqueConstraint("uk_email", listOf("email"))
            )

            assertThat(uniqueConstraintCommand.getUniqueConstraints(table.id!!)).hasSize(1)

            service.delete(table.id!!)

            assertThat(uniqueConstraintCommand.getUniqueConstraints(table.id!!)).isEmpty()
        }

        @Test
        @DisplayName("테이블 삭제 시 모든 자식 요소가 삭제된다")
        fun deletesAllChildElements() {
            val table = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )

            columnCommand.addColumn(table.id!!, TestFixtures.createColumn("id", LogicalType.LONG))
            columnCommand.addColumn(table.id!!, TestFixtures.createColumn("name", LogicalType.STRING))
            indexCommand.addIndex(table.id!!, TestFixtures.createIndex("idx_name", listOf("name")))
            uniqueConstraintCommand.addUniqueConstraint(
                table.id!!,
                TestFixtures.createUniqueConstraint("uk_email", listOf("email"))
            )

            service.delete(table.id!!)

            assertThat(tableRepository.findById(table.id!!)).isNull()
            assertThat(columnCommand.getColumns(table.id!!)).isEmpty()
            assertThat(indexCommand.getIndexes(table.id!!)).isEmpty()
            assertThat(uniqueConstraintCommand.getUniqueConstraints(table.id!!)).isEmpty()
        }

        @Test
        @DisplayName("다른 테이블의 자식 요소는 영향받지 않음")
        fun doesNotAffectOtherTableChildren() {
            val table1 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "users")
            )
            val table2 = tableRepository.addTable(
                TestFixtures.createTable(projectId = 1L, name = "orders")
            )

            columnCommand.addColumn(table1.id!!, TestFixtures.createColumn("id", LogicalType.LONG))
            columnCommand.addColumn(table2.id!!, TestFixtures.createColumn("id", LogicalType.LONG))
            indexCommand.addIndex(table2.id!!, TestFixtures.createIndex("idx_id", listOf("id")))

            service.delete(table1.id!!)

            assertThat(columnCommand.getColumns(table2.id!!)).hasSize(1)
            assertThat(indexCommand.getIndexes(table2.id!!)).hasSize(1)
        }
    }

    @Nested
    @DisplayName("테이블 존재 여부 검증")
    inner class TableExistsValidationTest {

        @Test
        @DisplayName("존재하지 않는 테이블 삭제 시 예외 발생")
        fun throwsExceptionForNonExistentTable() {
            assertThatThrownBy { service.delete(999L) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Table not found: 999")
        }
    }
}
