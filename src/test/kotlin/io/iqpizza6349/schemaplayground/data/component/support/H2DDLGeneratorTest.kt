package io.iqpizza6349.schemaplayground.data.component.support

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.fixture.TestFixtures
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class H2DDLGeneratorTest {

    private lateinit var generator: H2DDLGenerator

    @BeforeEach
    fun setUp() {
        generator = H2DDLGenerator()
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

        @Test
        @DisplayName("복합 Primary Key를 포함한 테이블 DDL 생성")
        fun generateTableWithCompositePrimaryKey() {
            val table = TestFixtures.createTable(
                name = "order_items",
                columns = listOf(
                    TestFixtures.createColumn("order_id", LogicalType.LONG, nullable = false),
                    TestFixtures.createColumn("item_id", LogicalType.LONG, nullable = false)
                ),
                primaryKey = TestFixtures.createPrimaryKey("order_id", "item_id")
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("CONSTRAINT order_items_PK PRIMARY KEY (order_id, item_id)")
        }

        @Test
        @DisplayName("Unique Constraint를 포함한 테이블 DDL 생성")
        fun generateTableWithUniqueConstraint() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("email", LogicalType.STRING, length = 255, nullable = false)
                ),
                uniqueConstraints = listOf(
                    TestFixtures.createUniqueConstraint("uk_email", listOf("email"))
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("CONSTRAINT uk_email UNIQUE (email)")
        }

        @Test
        @DisplayName("이름 없는 Unique Constraint에 자동 이름 생성")
        fun generateTableWithAutoNamedUniqueConstraint() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("email", LogicalType.STRING, length = 255)
                ),
                uniqueConstraints = listOf(
                    TestFixtures.createUniqueConstraint(null, listOf("email"))
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("CONSTRAINT UK_users_email UNIQUE (email)")
        }

        @Test
        @DisplayName("Default 값을 포함한 컬럼 DDL 생성")
        fun generateColumnWithDefaultValue() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("is_active", LogicalType.BOOLEAN, defaultValue = "true")
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("is_active BOOLEAN DEFAULT true")
        }

        @Test
        @DisplayName("Auto Increment BIGINT 컬럼 DDL 생성")
        fun generateAutoIncrementBigintColumn() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.LONG, nullable = false, autoIncrement = true)
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("id BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL")
        }

        @Test
        @DisplayName("Auto Increment INTEGER 컬럼 DDL 생성")
        fun generateAutoIncrementIntegerColumn() {
            val table = TestFixtures.createTable(
                name = "users",
                columns = listOf(
                    TestFixtures.createColumn("id", LogicalType.INT, nullable = false, autoIncrement = true)
                )
            )

            val ddl = generator.generateCreateTable(table)

            assertThat(ddl).contains("id INTEGER GENERATED BY DEFAULT AS IDENTITY NOT NULL")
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

            assertThat(ddl).contains("id BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL")
            assertThat(ddl).doesNotContain("DEFAULT 100")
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
        @DisplayName("복합 컬럼 인덱스 DDL 생성")
        fun generateCompositeIndex() {
            val table = TestFixtures.createTable(
                name = "users",
                indexes = listOf(
                    TestFixtures.createIndex("idx_name_email", listOf("name", "email"))
                )
            )

            val indexes = generator.generateCreateIndex(table)

            assertThat(indexes[0]).contains("ON users (name, email)")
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

        @Test
        @DisplayName("스키마를 포함한 인덱스 DDL 생성")
        fun generateIndexWithSchema() {
            val table = TestFixtures.createTable(
                name = "users",
                indexes = listOf(
                    TestFixtures.createIndex("idx_name", listOf("name"))
                )
            )

            val indexes = generator.generateCreateIndex(table, "my_schema")

            assertThat(indexes[0]).contains("ON my_schema.users")
        }

        @Test
        @DisplayName("인덱스가 없으면 빈 리스트 반환")
        fun emptyIndexesReturnEmptyList() {
            val table = TestFixtures.createTable(name = "users")
            val indexes = generator.generateCreateIndex(table)

            assertThat(indexes).isEmpty()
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
    @DisplayName("LogicalType 매핑")
    inner class LogicalTypeMappingTest {

        @Test
        @DisplayName("STRING -> VARCHAR(length) 또는 VARCHAR(255)")
        fun mapString() {
            assertThat(generator.mapLogicalType(LogicalType.STRING, 100, null)).isEqualTo("VARCHAR(100)")
            assertThat(generator.mapLogicalType(LogicalType.STRING, null, null)).isEqualTo("VARCHAR(255)")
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
        @DisplayName("DECIMAL -> DECIMAL(length, scale)")
        fun mapDecimal() {
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, 10, 2)).isEqualTo("DECIMAL(10, 2)")
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, 10, null)).isEqualTo("DECIMAL(10, 0)")
            assertThat(generator.mapLogicalType(LogicalType.DECIMAL, null, null)).isEqualTo("DECIMAL(10, 2)")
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
}
