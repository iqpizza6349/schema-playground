package io.iqpizza6349.schemaplayground.data.command

import io.iqpizza6349.schemaplayground.data.domain.UniqueConstraintDef

interface UniqueConstraintCommand {

    fun insert(tableId: Long, uniqueConstraint: UniqueConstraintDef): UniqueConstraintDef

    fun delete(tableId: Long, uniqueConstraint: UniqueConstraintDef)

    fun deleteByTableId(tableId: Long)
}