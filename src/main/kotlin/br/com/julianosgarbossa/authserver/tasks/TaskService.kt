package br.com.julianosgarbossa.authserver.tasks

import br.com.julianosgarbossa.authserver.exceptions.NotFoundException
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class TaskService(val repository: TaskRepository) {
    fun insert(task: Task): Task =
        save(task)
            .also { log.info("Task {} added.", it.id) }

    fun findAll() = repository.findAll()

    fun findById(id: Long) = repository.findByIdOrNull(id) ?: throw NotFoundException(id)

    fun save(task: Task) = repository.save(task)

    companion object {
        val log = LoggerFactory.getLogger(TaskService::class.java)
    }
}
