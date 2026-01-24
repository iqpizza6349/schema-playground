package io.iqpizza6349.schemaplayground.app.jdbc

interface Persistable<ID> {
    fun getPrimaryKey(): ID?
    fun isNew(): Boolean = getPrimaryKey() == null
}
