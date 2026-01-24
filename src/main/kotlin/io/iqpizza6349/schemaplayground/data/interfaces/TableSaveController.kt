package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.data.application.TableRetrieveService
import io.iqpizza6349.schemaplayground.data.application.TableUpdateService
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class TableSaveController(
    private val tableRetrieveService: TableRetrieveService,
    private val tableUpdateService: TableUpdateService
) {

    @PutMapping("/api/tables/{id}")
    fun saveTable(
        @PathVariable id: Long,
        @RequestBody request: UpdateTableRequest,
        requestContext: RequestContext
    ): Response {
        return try {
            val existing = tableRetrieveService.findById(id)
            val updated = request.toTableDef(existing)
            val saved = tableUpdateService.update(updated)
            SuccessResponseFactory.of(
                result = TableResponse.fromEntity(saved),
                requestContext = requestContext
            )
        } catch (e: NoSuchElementException) {
            FailResponse(
                errorCode = "404",
                errorMessage = e.message ?: "Table not found",
                requestContext = requestContext
            )
        } catch (e: IllegalArgumentException) {
            FailResponse(
                errorCode = "400",
                errorMessage = e.message ?: "Bad request",
                requestContext = requestContext
            )
        }
    }
}
