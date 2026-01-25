package io.iqpizza6349.schemaplayground.sandbox.query

interface SchemaQuery {

    fun findTablesFromPublicSchema(): List<String>
}