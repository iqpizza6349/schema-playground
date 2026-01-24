package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.data.application.TableCreateService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class TableCreateController(
    private val tableCreateService: TableCreateService
) {

    @PostMapping("/api/tables")
    fun createTable(
        @RequestBody request: CreateTableRequest,
        requestContext: RequestContext
    ) : Response {
        return try {
            val table = tableCreateService.create(request.projectId, request.name)
            SuccessResponseFactory.of(
                result = TableResponse.fromEntity(table),
                requestContext = requestContext
            )
        } catch (e: NoSuchElementException) {
            FailResponse(
                errorCode = "404",
                errorMessage = "Not Found",
                requestContext = requestContext
            )
        }
    }


}