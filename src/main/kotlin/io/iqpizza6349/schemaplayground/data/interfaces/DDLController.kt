package io.iqpizza6349.schemaplayground.data.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.FailResponse
import io.iqpizza6349.schemaplayground.app.interfaces.Response
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.data.application.DDLGeneratorService
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/ddl")
class DDLController(
    private val ddlGeneratorService: DDLGeneratorService
) {

    @PostMapping("/tables/{id}")
    fun generateDDLForTable(
        @PathVariable id: Long,
        @RequestParam(required = false, defaultValue = "H2") dialect: DatabaseDialect,
        requestContext: RequestContext
    ) : Response {
        return try {
            val ddlScript = ddlGeneratorService.generateDDL(id, dialect)
            SuccessResponseFactory.of(
                result = ddlScript,
                requestContext = requestContext
            )
        } catch (e: NoSuchElementException) {
            FailResponse(
                errorCode = "404",
                errorMessage = "Not Found",
                requestContext = requestContext
            )
        } catch (e: UnsupportedOperationException) {
            FailResponse(
                errorCode = "400",
                errorMessage = "Bad Request",
                requestContext = requestContext
            )
        }
    }

    @GetMapping("/projects/{id}")
    fun generateDDLForProject(
        @PathVariable id: Long,
        @RequestParam(required = false, defaultValue = "H2") dialect: DatabaseDialect,
        requestContext: RequestContext
    ) : Response {
        return try {
            val ddlScript = ddlGeneratorService.generateDDLForProject(id, dialect)
            SuccessResponseFactory.of(
                result = ddlScript,
                requestContext = requestContext
            )
        } catch (e: NoSuchElementException) {
            FailResponse(
                errorCode = "404",
                errorMessage = "Not Found",
                requestContext = requestContext
            )
        } catch (e: UnsupportedOperationException) {
            FailResponse(
                errorCode = "400",
                errorMessage = "Bad Request",
                requestContext = requestContext
            )
        }
    }
}