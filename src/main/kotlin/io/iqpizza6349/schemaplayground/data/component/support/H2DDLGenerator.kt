package io.iqpizza6349.schemaplayground.data.component.support

import io.iqpizza6349.schemaplayground.data.component.AbstractDDLGenerator
import io.iqpizza6349.schemaplayground.data.domain.LogicalType

class H2DDLGenerator : AbstractDDLGenerator() {

    override fun mapLogicalType(
        logicalType: LogicalType,
        length: Int?,
        scale: Int?
    ): String {
        return when (logicalType) {
            LogicalType.STRING -> if (length != null) "VARCHAR(${length})" else "VARCHAR(255)"
            LogicalType.INT -> "INTEGER"
            LogicalType.LONG -> "BIGINT"
            LogicalType.DECIMAL -> {
                if (length != null && scale != null) {
                    "DECIMAL($length, $scale)"
                } else if (length != null) {
                    "DECIMAL($length, 0)"
                } else {
                    "DECIMAL(10, 2)"
                }
            }

            LogicalType.DATE -> "DATE"
            LogicalType.TIME -> "TIME"
            LogicalType.TIMESTAMP -> "TIMESTAMP"
            LogicalType.BOOLEAN -> "BOOLEAN"
        }
    }
}