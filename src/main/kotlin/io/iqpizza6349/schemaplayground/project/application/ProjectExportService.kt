package io.iqpizza6349.schemaplayground.project.application

import com.fasterxml.jackson.databind.ObjectMapper
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.stereotype.Service

@Service
class ProjectExportService(
    private val objectMapper: ObjectMapper
) {

    fun exportToJson(projectToExport: Project): String {
        return objectMapper.writerWithDefaultPrettyPrinter()
            .writeValueAsString(mapOf("project" to projectToExport))
    }
}