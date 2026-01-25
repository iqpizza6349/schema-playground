package io.iqpizza6349.schemaplayground.sandbox.command

interface SchemaCommand {

    fun execute(ddlScript: String)

}