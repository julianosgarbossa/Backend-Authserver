package br.com.julianosgarbossa.authserver.tasks.responses

import br.com.julianosgarbossa.authserver.tasks.Task
import br.com.julianosgarbossa.authserver.tasks.TaskStatus

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val projectId: Long?,
) {
    constructor(task: Task) : this(
        id = task.id!!,
        title = task.title,
        description = task.description,
        status = task.status,
        projectId = task.project?.id,
    )
}
