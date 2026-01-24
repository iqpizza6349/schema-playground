package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.data.domain.IndexDef

interface IndexCommand {

    fun insert(tableId: Long, index: IndexDef): IndexDef

    fun delete(index: IndexDef)

    fun deleteByTableId(tableId: Long)
}