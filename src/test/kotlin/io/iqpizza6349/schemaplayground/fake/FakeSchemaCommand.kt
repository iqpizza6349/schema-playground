package io.iqpizza6349.schemaplayground.fake

import io.iqpizza6349.schemaplayground.sandbox.command.SchemaCommand

class FakeSchemaCommand : SchemaCommand {

    private val executedScripts = mutableListOf<String>()
    private var shouldThrowException = false
    private var exceptionMessage = "Simulated exception"

    fun clear() {
        executedScripts.clear()
        shouldThrowException = false
        exceptionMessage = "Simulated exception"
    }

    fun getExecutedScripts(): List<String> {
        return executedScripts.toList()
    }

    fun setThrowException(shouldThrow: Boolean, message: String = "Simulated exception") {
        shouldThrowException = shouldThrow
        exceptionMessage = message
    }

    override fun execute(ddlScript: String) {
        if (shouldThrowException) {
            throw RuntimeException(exceptionMessage)
        }
        executedScripts.add(ddlScript)
    }
}
