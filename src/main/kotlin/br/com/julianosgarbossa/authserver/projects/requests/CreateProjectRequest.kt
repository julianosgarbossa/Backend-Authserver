package br.com.julianosgarbossa.authserver.projects.requests

import br.com.julianosgarbossa.authserver.projects.Project
import br.com.julianosgarbossa.authserver.projects.ProjectStatus
import jakarta.validation.constraints.NotBlank

data class CreateProjectRequest(
    @NotBlank
    val name: String?,

    @NotBlank
    val description: String?,

    val status: String?,
) {
    fun toProject() = Project(
        name = name!!,
        description = description!!,
        status = status?.let { ProjectStatus.find(it) } ?: ProjectStatus.ACTIVE,
    )
}
