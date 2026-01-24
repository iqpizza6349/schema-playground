package io.iqpizza6349.schemaplayground.project.command

import io.iqpizza6349.schemaplayground.app.jdbc.insertAndReturnKey
import io.iqpizza6349.schemaplayground.app.jdbc.params
import io.iqpizza6349.schemaplayground.project.domain.Project
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository

@Component
class ProjectCommandImpl(
    @param:Qualifier("metadataJdbcTemplate") private val jdbcTemplate: NamedParameterJdbcTemplate
) : ProjectCommand {

    override fun insert(project: Project): Project {
        val generatedId = jdbcTemplate.insertAndReturnKey(
            """
                INSERT INTO project (name, target_dialect)
                VALUES (:name, :targetDialect)
            """.trimIndent(),
            params {
                put("name", project.name)
                put("targetDialect", project.targetDialect.name)
            }
        )
        return project.copy(id = generatedId)
    }

    override fun update(project: Project): Project {
        jdbcTemplate.update(
            """
                UPDATE project
                SET name = :name, target_dialect = :targetDialect
                WHERE id = :id
            """.trimIndent(),
            params {
                put("id", project.id)
                put("name", project.name)
                put("targetDialect", project.targetDialect.name)
            }
        )
        return project
    }

    override fun deleteById(id: Long) {
        jdbcTemplate.update(
            """
                DELETE FROM project
                WHERE id = :id
            """.trimIndent(),
            params {
                put("id", id)
            }
        )
    }
}