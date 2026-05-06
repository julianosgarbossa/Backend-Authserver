package br.com.julianosgarbossa.authserver.tasks

import br.com.julianosgarbossa.authserver.exceptions.BadRequestException

enum class TaskStatus {
    TODO, DOING, DONE;

    companion object {
        fun findOrNull(status: String?) =
            status?.let { value -> entries.find { it.name == value.uppercase() } }

        fun find(status: String) =
            findOrNull(status) ?: throw BadRequestException("Unknown task status $status")
    }
}
