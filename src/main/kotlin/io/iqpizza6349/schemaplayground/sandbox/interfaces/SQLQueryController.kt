package io.iqpizza6349.schemaplayground.sandbox.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponse
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.sandbox.QueryResult
import io.iqpizza6349.schemaplayground.sandbox.application.SQLExecutorService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/sql")
class SQLQueryController(
    private val sqlExecutor: SQLExecutorService
) {

    @PostMapping("/query")
    fun executeQuery(
        @RequestBody sqlRequest: SQLRequest,
        requestContext: RequestContext
    ) : Response {
        return try {
            SuccessResponseFactory.of(
                result = sqlExecutor.executeQuery(sqlRequest.sql),
                requestContext = requestContext
            )
        } catch (e: Exception) {
            FailResponse(
                errorCode = "400",
                errorMessage = e.message ?: "Unknown error",
                requestContext = requestContext
            )
        }
    }

    @PostMapping("/update")
    fun executeUpdate(
        @RequestBody sqlRequest: SQLRequest,
        requestContext: RequestContext
    ) : Response {
        return try {
            return SuccessResponseFactory.of(
                result = sqlExecutor.executeUpdate(sqlRequest.sql),
                requestContext = requestContext
            )
        } catch (e: IllegalArgumentException) {
            FailResponse(
                errorCode = "409",
                errorMessage = e.message ?: "Unknown error",
                requestContext = requestContext
            )
        } catch (e: IllegalStateException) {
            FailResponse(
                errorCode = "400",
                errorMessage = e.message ?: "Failed to execute statement",
                requestContext = requestContext
            )
        }
    }
}