package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.data.application.TableRetrieveService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class TableRetrieveController(
    private val tableRetrieveService: TableRetrieveService
) {

    @GetMapping("/api/tables/{id}")
    fun retrieveTable(
        @PathVariable id: Long,
        requestContext: RequestContext
    ): Response {
        return try {
            val table = tableRetrieveService.findById(id)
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

    @GetMapping("/api/tables/project/{projectId}")
    fun retrieveTableByProject(
        @PathVariable projectId: Long,
        requestContext: RequestContext
    ) : Response {
        return try {
            val tables = tableRetrieveService.findAllByProject(projectId)
            SuccessResponseFactory.of(
                result = tables.map { TableResponse.fromEntity(it) },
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