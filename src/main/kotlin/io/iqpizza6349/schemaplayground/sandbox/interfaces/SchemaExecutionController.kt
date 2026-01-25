package io.iqpizza6349.schemaplayground.sandbox.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.sandbox.application.SchemaExecutorService
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/schema")
class SchemaExecutionController(
    private val schemaExecutor: SchemaExecutorService
) {

    @PostMapping("/execute/{projectId}")
    fun executeSchema(
        @PathVariable projectId: Long,
        requestContext: RequestContext
    ) : Response {
        return try {
            SuccessResponseFactory.of(
                result = schemaExecutor.executeDDL(projectId),
                requestContext = requestContext
            )
        } catch (e: Exception) {
            FailResponse(
                errorCode = "400",
                errorMessage = e.message ?: "unknown error",
                requestContext = requestContext
            )
        }
    }

    @PostMapping("/reset/{projectId}")
    fun resetSandbox(
        @PathVariable projectId: Long,
        requestContext: RequestContext
    ) : Response {
        return try {
            SuccessResponseFactory.of(
                result = schemaExecutor.resetSandbox(projectId),
                requestContext = requestContext
            )
        } catch (e: Exception) {
            FailResponse(
                errorCode = "400",
                errorMessage = e.message ?: "unknown error",
                requestContext = requestContext
            )
        }
    }
}