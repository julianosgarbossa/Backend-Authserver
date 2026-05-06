package br.com.julianosgarbossa.authserver.projects

import br.com.julianosgarbossa.authserver.exceptions.BadRequestException

enum class ProjectStatus {
    ACTIVE, PAUSED, FINISHED;

    companion object {
        fun findOrNull(status: String?) =
            status?.let { value -> entries.find { it.name == value.uppercase() } }

        fun find(status: String) =
            findOrNull(status) ?: throw BadRequestException("Unknown project status $status")
    }
}
