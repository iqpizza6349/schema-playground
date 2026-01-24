package io.iqpizza6349.schemaplayground.project.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponse
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.project.application.ProjectCreateService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class ProjectCreateController(
    private val projectCreateService: ProjectCreateService
) {

    @PostMapping("/api/projects")
    fun create(
        @RequestBody request: CreateProjectRequest,
        requestContext: RequestContext
    ): SuccessResponse<Unit> {
        return SuccessResponseFactory.of(
            result = projectCreateService.createProject(request.name, request.targetDialect),
            requestContext = requestContext
        )
    }
}
