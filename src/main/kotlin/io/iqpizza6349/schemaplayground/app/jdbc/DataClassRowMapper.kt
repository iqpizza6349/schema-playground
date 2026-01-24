package io.iqpizza6349.schemaplayground.app.jdbc

import org.springframework.jdbc.core.RowMapper
import java.math.BigDecimal
import java.sql.ResultSet
import java.sql.SQLException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.full.primaryConstructor

/**
 * Kotlin data class 를 위한 범용 RowMapper
 *
 * @param T 매핑할 data class 타입
 * @param columnNameMapping 프로퍼티명 -> DB 칼럼명 매핑 (snake_case 자동 변환이 기본)
 */
class DataClassRowMapper<T : Any>(
    private val kClass: KClass<T>,
    private val columnNameMapping: Map<String, String> = emptyMap(),
    private val enumMapper: Map<KClass<*>, (String) -> Any> = emptyMap(),
) : RowMapper<T> {

    override fun mapRow(rs: ResultSet, rowNum: Int): T {
        val constructor = kClass.primaryConstructor
            ?: throw IllegalArgumentException("${kClass.simpleName} has no primary constructor")

        val args = constructor.parameters.mapNotNull { param ->
            val columnName = columnNameMapping[param.name] ?: param.name!!.toSnakeCase()
            if (!hasColumn(rs, columnName)) {
                if (param.isOptional) return@mapNotNull null
                throw IllegalArgumentException("Column '$columnName' not found for required parameter '${param.name}'")
            }
            param to getValueFromResultSet(rs, columnName, param)
        }.toMap()

        return constructor.callBy(args)
    }

    private fun hasColumn(rs: ResultSet, columnName: String): Boolean {
        return try {
            rs.findColumn(columnName)
            true
        } catch (e: SQLException) {
            false
        }
    }

    private fun getValueFromResultSet(rs: ResultSet, columnName: String, param: KParameter): Any? {
        val classifier = param.type.classifier as? KClass<*>

        return when {
            rs.getObject(columnName) == null -> {
                if (param.type.isMarkedNullable || param.isOptional) null
                else throw IllegalArgumentException("$columnName is nullable, but ${param.name} isn't nullable")
            }

            // 기본 타입 매핑
            classifier == String::class -> rs.getString(columnName)
            classifier == Int::class -> rs.getInt(columnName)
            classifier == Long::class -> rs.getLong(columnName)
            classifier == Double::class -> rs.getDouble(columnName)
            classifier == Float::class -> rs.getFloat(columnName)
            classifier == Boolean::class -> rs.getBoolean(columnName)
            classifier == LocalDateTime::class -> rs.getTimestamp(columnName)
            classifier == LocalDate::class -> rs.getDate(columnName)
            classifier == LocalTime::class -> rs.getTime(columnName)
            classifier == BigDecimal::class -> rs.getBigDecimal(columnName)

            // Enum 처리
            classifier != null && classifier.java.isEnum -> {
                val enumValue = rs.getString(columnName)
                enumMapper[classifier]?.invoke(enumValue)
                    ?: java.lang.Enum.valueOf(classifier.java as Class<out Enum<*>>, enumValue)
            }

            else -> rs.getObject(columnName)
        }
    }

    private fun String.toSnakeCase(): String {
        return this.replace(Regex("([a-z])([A-Z])")) {
            "${it.groupValues[1]}_${it.groupValues[2]}"
        }.lowercase()
    }

    companion object {
        inline fun <reified T : Any> create(
            columnNameMapping: Map<String, String> = emptyMap(),
            enumMapper: Map<KClass<*>, (String) -> Any> = emptyMap(),
        ) : DataClassRowMapper<T> {
            return DataClassRowMapper(T::class, columnNameMapping, enumMapper)
        }
    }
}