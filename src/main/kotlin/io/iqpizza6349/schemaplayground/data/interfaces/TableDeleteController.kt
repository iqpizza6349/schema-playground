package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.data.application.TableDeleteService
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class TableDeleteController(
    private val tableDeleteService: TableDeleteService
) {

    @DeleteMapping("/api/tables/{id}")
    fun deleteTable(
        @PathVariable id: Long,
        requestContext: RequestContext
    ) : Response {
        return try {
            tableDeleteService.delete(id)
            SuccessResponseFactory.of(
                result = Unit,
                requestContext = requestContext,
                message = "Table deleted successfully"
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