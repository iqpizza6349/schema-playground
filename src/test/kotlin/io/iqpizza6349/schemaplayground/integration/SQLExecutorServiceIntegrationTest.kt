package io.iqpizza6349.schemaplayground.integration

import io.iqpizza6349.schemaplayground.sandbox.application.SQLExecutorService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource

class SQLExecutorServiceIntegrationTest {

    private lateinit var jdbcTemplate: JdbcTemplate
    private lateinit var service: SQLExecutorService

    @BeforeEach
    fun setUp() {
        val dataSource = DriverManagerDataSource().apply {
            setDriverClassName("org.h2.Driver")
            url = "jdbc:h2:mem:sql_executor_test_${System.currentTimeMillis()};DB_CLOSE_DELAY=-1"
            username = "sa"
            password = ""
        }
        jdbcTemplate = JdbcTemplate(dataSource)
        service = SQLExecutorService(jdbcTemplate)

        // 테스트용 테이블 생성
        jdbcTemplate.execute("""
            CREATE TABLE users (
                id BIGINT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(255),
                age INT,
                is_active BOOLEAN DEFAULT TRUE
            )
        """.trimIndent())

        // 테스트 데이터 삽입
        jdbcTemplate.execute("INSERT INTO users (id, name, email, age, is_active) VALUES (1, 'Alice', 'alice@test.com', 25, true)")
        jdbcTemplate.execute("INSERT INTO users (id, name, email, age, is_active) VALUES (2, 'Bob', 'bob@test.com', 30, true)")
        jdbcTemplate.execute("INSERT INTO users (id, name, email, age, is_active) VALUES (3, 'Charlie', 'charlie@test.com', 35, false)")
    }

    @AfterEach
    fun tearDown() {
        try {
            jdbcTemplate.execute("DROP TABLE IF EXISTS users")
        } catch (e: Exception) {
            // Ignore
        }
    }

    @Nested
    @DisplayName("executeQuery - SELECT 쿼리 실행")
    inner class ExecuteQueryTest {

        @Test
        @DisplayName("SELECT 쿼리 실행 및 결과 반환")
        fun executesSelectQuery() {
            val result = service.executeQuery("SELECT * FROM users ORDER BY id")

            assertThat(result.columns).containsExactlyInAnyOrder("ID", "NAME", "EMAIL", "AGE", "IS_ACTIVE")
            assertThat(result.rows).hasSize(3)
            assertThat(result.rowCount).isEqualTo(3)
        }

        @Test
        @DisplayName("빈 결과 반환")
        fun returnsEmptyResultForNoMatches() {
            val result = service.executeQuery("SELECT * FROM users WHERE id = 999")

            assertThat(result.columns).isEmpty()
            assertThat(result.rows).isEmpty()
            assertThat(result.rowCount).isEqualTo(0)
        }

        @Test
        @DisplayName("WHERE 조건이 있는 SELECT")
        fun executesSelectWithWhereClause() {
            val result = service.executeQuery("SELECT name, email FROM users WHERE age > 28")

            assertThat(result.rows).hasSize(2)
            assertThat(result.rows.map { it["NAME"] }).containsExactlyInAnyOrder("Bob", "Charlie")
        }

        @Test
        @DisplayName("COUNT 쿼리")
        fun executesCountQuery() {
            val result = service.executeQuery("SELECT COUNT(*) as total FROM users")

            assertThat(result.rows).hasSize(1)
            assertThat((result.rows[0]["TOTAL"] as Number).toLong()).isEqualTo(3L)
        }

        @Test
        @DisplayName("집계 함수가 포함된 쿼리")
        fun executesAggregateQuery() {
            val result = service.executeQuery("SELECT AVG(age) as avg_age, MAX(age) as max_age FROM users")

            assertThat(result.rows).hasSize(1)
            assertThat((result.rows[0]["MAX_AGE"] as Number).toInt()).isEqualTo(35)
        }

        @Test
        @DisplayName("SELECT가 아닌 쿼리 거부")
        fun rejectsNonSelectQuery() {
            assertThatThrownBy { service.executeQuery("INSERT INTO users (id, name) VALUES (4, 'Dave')") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Only SELECT queries are allowed")
        }

        @Test
        @DisplayName("UPDATE 쿼리 거부")
        fun rejectsUpdateQuery() {
            assertThatThrownBy { service.executeQuery("UPDATE users SET name = 'Updated'") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Only SELECT queries are allowed")
        }

        @Test
        @DisplayName("DELETE 쿼리 거부")
        fun rejectsDeleteQuery() {
            assertThatThrownBy { service.executeQuery("DELETE FROM users") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Only SELECT queries are allowed")
        }
    }

    @Nested
    @DisplayName("executeUpdate - DML 실행")
    inner class ExecuteUpdateTest {

        @Test
        @DisplayName("INSERT 실행 및 영향 행 수 반환")
        fun executesInsert() {
            val result = service.executeUpdate("INSERT INTO users (id, name, email, age) VALUES (4, 'Dave', 'dave@test.com', 40)")

            assertThat(result.affectedRows).isEqualTo(1)

            // 확인
            val queryResult = service.executeQuery("SELECT * FROM users WHERE id = 4")
            assertThat(queryResult.rows).hasSize(1)
            assertThat(queryResult.rows[0]["NAME"]).isEqualTo("Dave")
        }

        @Test
        @DisplayName("UPDATE 실행 및 영향 행 수 반환")
        fun executesUpdate() {
            val result = service.executeUpdate("UPDATE users SET age = 26 WHERE id = 1")

            assertThat(result.affectedRows).isEqualTo(1)

            // 확인
            val queryResult = service.executeQuery("SELECT age FROM users WHERE id = 1")
            assertThat((queryResult.rows[0]["AGE"] as Number).toInt()).isEqualTo(26)
        }

        @Test
        @DisplayName("여러 행 UPDATE")
        fun updatesMultipleRows() {
            val result = service.executeUpdate("UPDATE users SET is_active = false WHERE age >= 30")

            assertThat(result.affectedRows).isEqualTo(2)
        }

        @Test
        @DisplayName("DELETE 실행 및 영향 행 수 반환")
        fun executesDelete() {
            val result = service.executeUpdate("DELETE FROM users WHERE id = 1")

            assertThat(result.affectedRows).isEqualTo(1)

            // 확인
            val queryResult = service.executeQuery("SELECT * FROM users")
            assertThat(queryResult.rows).hasSize(2)
        }

        @Test
        @DisplayName("여러 행 DELETE")
        fun deletesMultipleRows() {
            val result = service.executeUpdate("DELETE FROM users WHERE age > 25")

            assertThat(result.affectedRows).isEqualTo(2)
        }

        @Test
        @DisplayName("영향받는 행이 없는 UPDATE")
        fun returnsZeroForNoMatch() {
            val result = service.executeUpdate("UPDATE users SET name = 'Nobody' WHERE id = 999")

            assertThat(result.affectedRows).isEqualTo(0)
        }

        @Test
        @DisplayName("SELECT 쿼리 거부")
        fun rejectsSelectQuery() {
            assertThatThrownBy { service.executeUpdate("SELECT * FROM users") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Use query endpoint for SELECT statements")
        }

        @Test
        @DisplayName("CREATE DDL 거부")
        fun rejectsCreateDDL() {
            assertThatThrownBy { service.executeUpdate("CREATE TABLE test (id INT)") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("DDL statements are not allowed")
        }

        @Test
        @DisplayName("DROP DDL 거부")
        fun rejectsDropDDL() {
            assertThatThrownBy { service.executeUpdate("DROP TABLE users") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("DDL statements are not allowed")
        }

        @Test
        @DisplayName("ALTER DDL 거부")
        fun rejectsAlterDDL() {
            assertThatThrownBy { service.executeUpdate("ALTER TABLE users ADD column test VARCHAR(100)") }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("DDL statements are not allowed")
        }
    }

    @Nested
    @DisplayName("SQL 오류 처리")
    inner class SqlErrorHandlingTest {

        @Test
        @DisplayName("문법 오류가 있는 SELECT")
        fun handlesSyntaxErrorInSelect() {
            assertThatThrownBy { service.executeQuery("SELECT * FORM users") }
                .isInstanceOf(IllegalStateException::class.java)
        }

        @Test
        @DisplayName("존재하지 않는 테이블 조회")
        fun handlesNonExistentTable() {
            assertThatThrownBy { service.executeQuery("SELECT * FROM nonexistent") }
                .isInstanceOf(IllegalStateException::class.java)
        }

        @Test
        @DisplayName("중복 키 INSERT")
        fun handlesDuplicateKeyError() {
            assertThatThrownBy { service.executeUpdate("INSERT INTO users (id, name) VALUES (1, 'Duplicate')") }
                .isInstanceOf(IllegalStateException::class.java)
        }
    }
}
