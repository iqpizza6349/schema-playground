package io.iqpizza6349.schemaplayground.project.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.interfaces.PaginatedResult
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponse
import io.iqpizza6349.schemaplayground.app.interfaces.SuccessResponseFactory
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort
import io.iqpizza6349.schemaplayground.project.application.ProjectPaginateService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ProjectPaginateController(
    private val paginateService: ProjectPaginateService
) {

    @GetMapping("/api/projects")
    fun retrieve(
        requestContext: RequestContext
    ): SuccessResponse<PaginatedResult> {
        val pageRequest = PageRequest.of(0, 10, Sort.by("id", Sort.Direction.DESC))
        return SuccessResponseFactory.of(
            pageResult = paginateService.paginate(pageRequest),
            requestContext = requestContext,
            page = pageRequest.page,
            size = pageRequest.size
        )
    }
}