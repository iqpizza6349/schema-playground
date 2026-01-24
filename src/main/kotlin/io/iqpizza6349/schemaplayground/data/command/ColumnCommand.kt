package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.data.domain.ColumnDef

interface ColumnCommand {

    fun insert(tableId: Long, column: ColumnDef): ColumnDef

    fun update(tableId: Long, column: ColumnDef)

    /**
     * SET 에 사용되는 칼럼은 WHERE 절에 사용할 수 없으므로 tableId 만을 사용해서 Update
     */
    fun updateColumnName(tableId: Long, column: ColumnDef)

    fun delete(tableId: Long, column: ColumnDef)

    fun deleteByTableId(tableId: Long)
}