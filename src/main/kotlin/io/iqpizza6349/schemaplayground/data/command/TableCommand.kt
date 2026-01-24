package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.data.domain.TableDef

interface TableCommand {

    fun insert(table: TableDef): TableDef

    fun update(table: TableDef): TableDef

    fun save(table: TableDef): TableDef =
        if (table.isNew()) insert(table) else update(table)

    fun saveAggregate(table: TableDef): TableDef

    fun updateByUniqueKey(table: TableDef)

    fun deleteById(id: Long)
}