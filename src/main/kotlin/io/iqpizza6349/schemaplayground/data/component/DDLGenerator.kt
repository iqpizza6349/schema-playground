package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.domain.LogicalType
import io.iqpizza6349.schemaplayground.data.domain.TableDef

/**
 * DDL 스크립트를 자동으로 생성하는 생성 인터페이스입니다.
 */
interface DDLGenerator {

    fun generateCreateTable(table: TableDef) : String

    fun generateCreateIndex(table: TableDef) : List<String>

    fun generateDropTable(tableName: String) : String

    fun mapLogicalType(logicalType: LogicalType, length: Int?, scale: Int?) : String

}