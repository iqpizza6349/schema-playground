package io.iqpizza6349.schemaplayground.portal

import io.iqpizza6349.schemaplayground.app.jdbc.pagination.PageRequest
import io.iqpizza6349.schemaplayground.app.jdbc.pagination.Sort
import io.iqpizza6349.schemaplayground.data.application.TableRetrieveService
import io.iqpizza6349.schemaplayground.project.application.ProjectPaginateService
import io.iqpizza6349.schemaplayground.project.application.ProjectRetrieveService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam

@Controller
class PageController(
    private val projectRetrieveService: ProjectRetrieveService,
    private val projectPaginateService: ProjectPaginateService,
    private val tableRetrieveService: TableRetrieveService
) {

    @GetMapping("/")
    fun index(): String {
        return "index"
    }

    @GetMapping("/projects")
    fun paginateProjects(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        model: Model
    ): String {
        val pageRequest = PageRequest(page, size, Sort.by("id", Sort.Direction.DESC))
        val projects = projectPaginateService.paginate(pageRequest)
        model.addAttribute("projects", projects)
        return "project/list"
    }

    @GetMapping("/projects/{id}")
    fun projectDetail(
        @PathVariable id: Long,
        model: Model
    ) : String {
        return try {
            val project = projectRetrieveService.retrieveProject(id)
            val tables = tableRetrieveService.findAllByProject(project.id!!)
            model.addAttribute("project", project)
            model.addAttribute("tables", tables)
            "project/detail"
        } catch (e: RuntimeException) {
            when (e) {
                is NoSuchElementException,
                is IllegalArgumentException -> "redirect:/projects"
                else -> throw e
            }
        }
    }

    @GetMapping("/projects/{id}/design")
    fun tableDesigner(
        @PathVariable id: Long,
        model: Model
    ) : String {
        return try {
            val project = projectRetrieveService.retrieveProject(id)
            val tables = tableRetrieveService.findAllByProject(project.id!!)
            model.addAttribute("project", project)
            model.addAttribute("tables", tables)
            "table/design"
        } catch (e: RuntimeException) {
            when (e) {
                is NoSuchElementException,
                is IllegalArgumentException -> "redirect:/projects"
                else -> throw e
            }
        }
    }

    @GetMapping("/projects/{id}/ddl")
    fun ddlGenerator(
        @PathVariable id: Long,
        model: Model
    ) : String {
        return try {
            val project = projectRetrieveService.retrieveProject(id)
            model.addAttribute("project", project)
            "ddl/generator"
        } catch (e: RuntimeException) {
            when (e) {
                is NoSuchElementException,
                is IllegalArgumentException -> "redirect:/projects"
                else -> throw e
            }
        }
    }

    @GetMapping("/projects/{id}/sql")
    fun sqlEditor(
        @PathVariable id: Long,
        model: Model
    ) : String {
        return try {
            val project = projectRetrieveService.retrieveProject(id)
            model.addAttribute("project", project)
            "sql/editor"
        } catch (e: RuntimeException) {
            when (e) {
                is NoSuchElementException,
                is IllegalArgumentException -> "redirect:/projects"
                else -> throw e
            }
        }
    }
}