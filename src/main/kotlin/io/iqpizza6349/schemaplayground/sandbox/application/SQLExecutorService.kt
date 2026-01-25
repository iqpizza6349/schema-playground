package io.iqpizza6349.schemaplayground.sandbox.application

import io.iqpizza6349.schemaplayground.sandbox.QueryResult
import io.iqpizza6349.schemaplayground.sandbox.UpdateResult
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.dao.DataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import java.sql.SQLException

@Service
class SQLExecutorService(
    @param:Qualifier("sandboxJdbcTemplate") private val jdbcTemplate: JdbcTemplate,

) {

    private val logger = LoggerFactory.getLogger(SQLExecutorService::class.java)

    fun executeQuery(sql: String): QueryResult {
        val trimmedSql = sql.trimIndent()
        if (!trimmedSql.uppercase().startsWith("SELECT")) {
            throw IllegalArgumentException("Only SELECT queries are allowed in query execution")
        }

        val rows: List<Map<String, Any?>>
        try {
            rows = jdbcTemplate.queryForList(trimmedSql)
        } catch (e: SQLException) {
            logger.error("Error executing query: $sql", e)
            throw IllegalStateException(e.message ?: "Unknown error", e)
        } catch (e: DataAccessException) {
            logger.error("Error executing query: $sql", e)
            throw IllegalStateException(e.message ?: "Unknown error", e)
        }

        if (rows.isEmpty()) {
            return QueryResult.EMPTY
        }

        val columns = rows.first().keys.toList()
        return QueryResult(
            columns = columns,
            rows = rows
        )
    }

    fun executeUpdate(sql: String): UpdateResult {
        val trimmedSql = sql.trimIndent().uppercase()
        if (trimmedSql.startsWith("SELECT")) {
            throw IllegalArgumentException("Use query endpoint for SELECT statements")
        }

        if (trimmedSql.startsWith("CREATE") ||
            trimmedSql.startsWith("DROP") ||
            trimmedSql.startsWith("ALTER")
        ) {
            throw IllegalArgumentException("DDL statements are not allowed here. Use schema execution endpoint.")
        }

        val affectedRows: Int
        try {
            affectedRows = jdbcTemplate.update(sql)
        } catch (e: SQLException) {
            logger.error("Error executing update: $sql", e)
            throw IllegalStateException(e.message, e)
        } catch (e: DataAccessException) {
            logger.error("Error executing update: $sql", e)
            throw IllegalStateException(e.message, e)
        }

        return UpdateResult(affectedRows)
    }
}