package br.com.julianosgarbossa.authserver.tasks.requests

import br.com.julianosgarbossa.authserver.tasks.Task
import br.com.julianosgarbossa.authserver.tasks.TaskStatus
import jakarta.validation.constraints.NotBlank

data class CreateTaskRequest(
    @NotBlank
    val title: String?,

    @NotBlank
    val description: String?,

    val status: String?,
) {
    fun toTask() = Task(
        title = title!!,
        description = description!!,
        status = status?.let { TaskStatus.find(it) } ?: TaskStatus.TODO,
    )
}
