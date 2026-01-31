package io.iqpizza6349.schemaplayground.data.component.support

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PostgresDDLGeneratorTest {

    private lateinit var generator: PostgresDDLGenerator

    @BeforeEach
    fun setUp() {
        generator = PostgresDDLGenerator()
    }

    @Nested
    @DisplayName("스키마 관련 DDL")
    inner class SchemaOperationsTest {

        @Test
        @DisplayName("CREATE SCHEMA DDL 생성")
        fun generateCreateSchema() {
            val ddl = generator.generateCreateSchema("test_schema")
            assertThat(ddl).isEqualTo("CREATE SCHEMA IF NOT EXISTS test_schema;")
        }

        @Test
        @DisplayName("DROP SCHEMA DDL 생성")
        fun generateDropSchema() {
            val ddl = generator.generateDropSchema("test_schema")
            assertThat(ddl).isEqualTo("DROP SCHEMA IF EXISTS test_schema CASCADE;")
        }

        @Test
        @DisplayName("SET SCHEMA DDL 생성")
        fun generateSetSchema() {
            val ddl = generator.generateSetSchema("test_schema")
            assertThat(ddl).isEqualTo("SET SCHEMA test_schema;")
        }
    }

    @Nested
    @DisplayName("테이블 DDL 생성")
    inner class CreateTableTest {

        @Test
        @DisplayName("기본 테이블 DDL 생성")
        fun generateBasicTable() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false),
                    TestFixtures.createColumn("name", LogicalType.STRING, length = 100)
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS users")
            assertThat(ddl).contains("id BIGINT NOT NULL")
            assertThat(ddl).contains("name VARCHAR(100)")
        }

        @Test
        @DisplayName("스키마를 포함한 테이블 DDL 생성")
        fun generateTableWithSchema() {
            val table = TestFixtures.createTable(name = "users")
            val ddl = generator.generateCreateTable(table, "my_schema")

            assertThat(ddl).contains("CREATE TABLE IF NOT EXISTS my_schema.users")
        }

        @Test
        @DisplayName("Primary Key를 포함한 테이블 DDL 생성")
        fun generateTableWithPrimaryKey() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false)
                ),
                primaryKey = TestFixtures.createPrimaryKey("id")
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("CONSTRAINT users_PK PRIMARY KEY (id)")
        }
    }

    @Nested
    @DisplayName("인덱스 DDL 생성")
    inner class CreateIndexTest {

        @Test
        @DisplayName("일반 인덱스 DDL 생성")
        fun generateIndex() {
            val table = TestFixtures.createTable(
                name = "users",
                indexes = listOf(
                    TestFixtures.createIndex("idx_name", listOf("name"))
                )
            )

            val indexes = generator.generateCreateIndex(table)

            assertThat(indexes).hasSize(1)
            assertThat(indexes[0]).contains("CREATE  INDEX idx_name ON users (name)")
        }

        @Test
        @DisplayName("Unique 인덱스 DDL 생성")
        fun generateUniqueIndex() {
            val table = TestFixtures.createTable(
                name = "users",
                indexes = listOf(
                    TestFixtures.createIndex("idx_email", listOf("email"), unique = true)
                )
            )

            val indexes = generator.generateCreateIndex(table)

            assertThat(indexes[0]).contains("CREATE UNIQUE INDEX idx_email")
        }
    }

    @Nested
    @DisplayName("DROP TABLE DDL")
    inner class DropTableTest {

        @Test
        @DisplayName("DROP TABLE DDL 생성")
        fun generateDropTable() {
            val ddl = generator.generateDropTable("users")
            assertThat(ddl).isEqualTo("DROP TABLE IF EXISTS users;")
        }

        @Test
        @DisplayName("스키마를 포함한 DROP TABLE DDL 생성")
        fun generateDropTableWithSchema() {
            val ddl = generator.generateDropTable("users", "my_schema")
            assertThat(ddl).isEqualTo("DROP TABLE IF EXISTS my_schema.users;")
        }
    }

    @Nested
    @DisplayName("LogicalType 매핑 - PostgreSQL 특화")
    inner class LogicalTypeMappingTest {

        @Test
        @DisplayName("STRING with length -> VARCHAR(length)")
        fun mapStringWithLength() {
            assertThat(generator.mapLogicalType(LogicalType.STRING, 100, null)).isEqualTo("VARCHAR(100)")
        }

        @Test
        @DisplayName("STRING without length -> TEXT (PostgreSQL 특화)")
        fun mapStringWithoutLength() {
            assertThat(generator.mapLogicalType(LogicalType.STRING, null, null)).isEqualTo("TEXT")
        }

        @Test
        @DisplayName("INT -> INTEGER")
        fun mapInt() {
            assertThat(generator.mapLogicalType(LogicalType.INT, null, null)).isEqualTo("INTEGER")
        }

        @Test
        @DisplayName("LONG -> BIGINT")
        fun mapLong() {
            assertThat(generator.mapLogicalType(LogicalType.LONG, null, null)).isEqualTo("BIGINT")
        }

        @Test
        @DisplayName("DECIMAL -> NUMERIC (PostgreSQL 특화)")
        fun mapDecimal() {
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, 10, 2)).isEqualTo("NUMERIC(10, 2)")
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, 10, null)).isEqualTo("NUMERIC(10, 0)")
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, null, null)).isEqualTo("NUMERIC(10, 2)")
        }

        @Test
        @DisplayName("DATE -> DATE")
        fun mapDate() {
            assertThat(generator.mapLogicalType(LogicalType.DATE, null, null)).isEqualTo("DATE")
        }

        @Test
        @DisplayName("TIME -> TIME")
        fun mapTime() {
            assertThat(generator.mapLogicalType(LogicalType.TIME, null, null)).isEqualTo("TIME")
        }

        @Test
        @DisplayName("TIMESTAMP -> TIMESTAMP")
        fun mapTimestamp() {
            assertThat(generator.mapLogicalType(LogicalType.TIMESTAMP, null, null)).isEqualTo("TIMESTAMP")
        }

        @Test
        @DisplayName("BOOLEAN -> BOOLEAN")
        fun mapBoolean() {
            assertThat(generator.mapLogicalType(LogicalType.BOOLEAN, null, null)).isEqualTo("BOOLEAN")
        }
    }

    @Nested
    @DisplayName("Auto Increment DDL 생성")
    inner class AutoIncrementTest {

        @Test
        @DisplayName("Auto Increment LONG -> BIGSERIAL")
        fun generateAutoIncrementBigserial() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false, autoIncrement = true)
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("id BIGSERIAL NOT NULL")
        }

        @Test
        @DisplayName("Auto Increment INT -> SERIAL")
        fun generateAutoIncrementSerial() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.INT, nullable = false, autoIncrement = true)
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("id SERIAL NOT NULL")
        }

        @Test
        @DisplayName("Auto Increment가 true면 defaultValue 무시")
        fun autoIncrementIgnoresDefaultValue() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false, autoIncrement = true, defaultValue = "100")
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("id BIGSERIAL NOT NULL")
            assertThat(ddl).doesNotContain("DEFAULT 100")
        }
    }

    @Nested
    @DisplayName("H2와 PostgreSQL의 차이점")
    inner class DifferenceFromH2Test {

        @Test
        @DisplayName("STRING without length: H2=VARCHAR(255), PostgreSQL=TEXT")
        fun stringWithoutLengthDifference() {
            val h2Generator = H2DDLGenerator()

            val h2Result = h2Generator.mapLogicalType(LogicalType.STRING, null, null)
            val pgResult = generator.mapLogicalType(LogicalType.STRING, null, null)

            assertThat(h2Result).isEqualTo("VARCHAR(255)")
            assertThat(pgResult).isEqualTo("TEXT")
        }

        @Test
        @DisplayName("DECIMAL: H2=DECIMAL, PostgreSQL=NUMERIC")
        fun decimalDifference() {
            val h2Generator = H2DDLGenerator()

            val h2Result = h2Generator.mapLogicalType(LogicalType.DECIMAL, 10, 2)
            val pgResult = generator.mapLogicalType(LogicalType.DECIMAL, 10, 2)

            assertThat(h2Result).isEqualTo("DECIMAL(10, 2)")
            assertThat(pgResult).isEqualTo("NUMERIC(10, 2)")
        }
    }
}
