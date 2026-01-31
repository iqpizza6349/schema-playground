package io.iqpizza6349.schemaplayground.data.component.support

import io.iqpizza6349.schemaplayground.data.component.AbstractDDLGenerator
import io.iqpizza6349.schemaplayground.data.domain.ColumnDef
import io.iqpizza6349.schemaplayground.data.domain.LogicalType

class PostgresDDLGenerator : AbstractDDLGenerator() {

    override fun mapLogicalType(
        logicalType: LogicalType,
        length: Int?,
        scale: Int?
    ): String {
        return when (logicalType) {
            LogicalType.STRING -> if (length != null) "VARCHAR(${length})" else "TEXT"
            LogicalType.INT -> "INTEGER"
            LogicalType.LONG -> "BIGINT"
            LogicalType.DECIMAL -> {
                if (length != null && scale != null) {
                    "NUMERIC($length, $scale)"
                } else if (length != null) {
                    "NUMERIC($length, 0)"
                } else {
                    "NUMERIC(10, 2)"
                }
            }

            LogicalType.DATE -> "DATE"
            LogicalType.TIME -> "TIME"
            LogicalType.TIMESTAMP -> "TIMESTAMP"
            LogicalType.BOOLEAN -> "BOOLEAN"
        }
    }

    override fun buildAutoIncrementType(column: ColumnDef): String {
        return when (column.logicalType) {
            LogicalType.INT -> "SERIAL"
            LogicalType.LONG -> "BIGSERIAL"
            else -> mapLogicalType(column.logicalType, column.length, column.scale)
        }
    }
}