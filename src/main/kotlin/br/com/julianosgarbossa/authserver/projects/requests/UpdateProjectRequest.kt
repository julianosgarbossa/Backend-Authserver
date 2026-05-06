package br.com.julianosgarbossa.authserver.projects.requests

import br.com.julianosgarbossa.authserver.projects.ProjectStatus
import jakarta.validation.constraints.NotBlank

data class UpdateProjectRequest(
    @NotBlank
    val name: String?,

    @NotBlank
    val description: String?,

    @NotBlank
    val status: String?,
) {
    fun status() = ProjectStatus.find(status!!)
}
