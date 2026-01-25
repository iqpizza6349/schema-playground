package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.data.domain.TableDef

/**
 * DDL 스크립트를 자동으로 생성하는 생성 인터페이스입니다.
 */
interface DDLGenerator {

    // 스키마 관련 메서드
    fun generateCreateSchema(schemaName: String): String

    fun generateDropSchema(schemaName: String): String

    fun generateSetSchema(schemaName: String): String

    // 테이블 관련 메서드 (스키마 지원)
    fun generateCreateTable(table: TableDef, schemaName: String? = null): String

    fun generateCreateIndex(table: TableDef, schemaName: String? = null): List<String>

    fun generateDropTable(tableName: String, schemaName: String? = null): String

    fun mapLogicalType(logicalType: LogicalType, length: Int?, scale: Int?): String

}