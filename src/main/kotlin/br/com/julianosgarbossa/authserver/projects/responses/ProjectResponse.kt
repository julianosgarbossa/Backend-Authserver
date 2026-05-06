package br.com.julianosgarbossa.authserver.projects.responses

import br.com.julianosgarbossa.authserver.projects.Project
import br.com.julianosgarbossa.authserver.projects.ProjectStatus

data class ProjectResponse(
    val id: Long,
    val name: String,
    val description: String,
    val status: ProjectStatus,
    val tasks: List<ProjectTaskResponse>,
) {
    constructor(project: Project) : this(
        id = project.id!!,
        name = project.name,
        description = project.description,
        status = project.status,
        tasks = project.tasks
            .sortedBy { it.id }
            .map { ProjectTaskResponse(it.id!!, it.title, it.status.name) }
    )
}

data class ProjectTaskResponse(
    val id: Long,
    val title: String,
    val status: String,
)
