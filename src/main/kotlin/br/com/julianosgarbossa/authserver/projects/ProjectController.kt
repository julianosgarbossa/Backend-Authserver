package br.com.julianosgarbossa.authserver.projects

import br.com.julianosgarbossa.authserver.projects.requests.CreateProjectRequest
import br.com.julianosgarbossa.authserver.projects.requests.UpdateProjectRequest
import br.com.julianosgarbossa.authserver.projects.responses.ProjectResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/projects")
class ProjectController(val projectService: ProjectService) {
    @SecurityRequirement(name = "jwt-auth")
    @PostMapping
    fun insert(@RequestBody @Valid project: CreateProjectRequest) =
        projectService.insert(project.toProject())
            .let { ProjectResponse(it) }
            .let { ResponseEntity.status(HttpStatus.CREATED).body(it) }

    @GetMapping
    fun list(
        @RequestParam status: String?,
        @RequestParam sortDir: String?,
    ) =
        projectService.findAll(status, sortDir)
            .map { ProjectResponse(it) }
            .let { ResponseEntity.ok(it) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) =
        projectService.findById(id)
            .let { ProjectResponse(it) }
            .let { ResponseEntity.ok(it) }

    @SecurityRequirement(name = "jwt-auth")
    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody @Valid project: UpdateProjectRequest): ResponseEntity<ProjectResponse> =
        projectService.update(
            id,
            Project(
                name = project.name!!,
                description = project.description!!,
                status = project.status(),
            )
        )
            ?.let { ProjectResponse(it) }
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.noContent().build()

    @SecurityRequirement(name = "jwt-auth")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = projectService.delete(id)

    @SecurityRequirement(name = "jwt-auth")
    @PutMapping("/{projectId}/tasks/{taskId}")
    fun addTask(@PathVariable projectId: Long, @PathVariable taskId: Long): ResponseEntity<Void> =
        projectService.addTask(projectId, taskId)
            .let { if (it) ResponseEntity.ok().build() else ResponseEntity.noContent().build() }

    @SecurityRequirement(name = "jwt-auth")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{projectId}/tasks/{taskId}")
    fun removeTask(@PathVariable projectId: Long, @PathVariable taskId: Long): ResponseEntity<Void> =
        projectService.removeTask(projectId, taskId)
            .let { if (it) ResponseEntity.ok().build() else ResponseEntity.noContent().build() }
}
