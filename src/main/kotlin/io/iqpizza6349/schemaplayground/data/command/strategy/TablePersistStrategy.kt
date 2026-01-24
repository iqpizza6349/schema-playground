package io.iqpizza6349.schemaplayground.data.command.strategy

import io.iqpizza6349.schemaplayground.data.domain.TableDef

interface TablePersistStrategy {
    fun persistChildren(tableId: Long, table: TableDef)
}
