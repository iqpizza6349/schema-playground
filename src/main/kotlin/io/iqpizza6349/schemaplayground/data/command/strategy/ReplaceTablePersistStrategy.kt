package io.iqpizza6349.schemaplayground.data.command.strategy

import io.iqpizza6349.schemaplayground.data.command.ColumnCommand
import io.iqpizza6349.schemaplayground.data.command.IndexCommand
import io.iqpizza6349.schemaplayground.data.command.UniqueConstraintCommand
import io.iqpizza6349.schemaplayground.data.domain.TableDef
import org.springframework.stereotype.Component

@Component
class ReplaceTablePersistStrategy(
    private val columnCommand: ColumnCommand,
    private val uniqueConstraintCommand: UniqueConstraintCommand,
    private val indexCommand: IndexCommand
) : TablePersistStrategy {

    override fun persistChildren(tableId: Long, table: TableDef) {
        // 1. 기존 자식 삭제
        columnCommand.deleteByTableId(tableId)
        uniqueConstraintCommand.deleteByTableId(tableId)
        indexCommand.deleteByTableId(tableId)

        // 2. 새 자식 삽입
        table.columns.forEach { columnCommand.insert(tableId, it) }
        table.uniqueConstraints.forEach { uniqueConstraintCommand.insert(tableId, it) }
        table.indexes.forEach { indexCommand.insert(tableId, it) }
    }
}
