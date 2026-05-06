package br.com.julianosgarbossa.authserver.projects

import br.com.julianosgarbossa.authserver.exceptions.BadRequestException
import br.com.julianosgarbossa.authserver.exceptions.NotFoundException
import br.com.julianosgarbossa.authserver.tasks.TaskService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class ProjectService(
    val repository: ProjectRepository,
    val taskService: TaskService,
) {
    fun insert(project: Project): Project {
        if (repository.findByName(project.name) != null) {
            throw BadRequestException("Project already exists")
        }

        return repository.save(project)
            .also { log.info("Project {} added.", it.id) }
    }

    fun findAll(status: String?, sortDir: String?): List<Project> {
        val sort = toNameSort(sortDir)
        val projectStatus = ProjectStatus.findOrNull(status)

        return if (projectStatus != null) repository.findByStatus(projectStatus, sort)
        else repository.findAll(sort)
    }

    fun findByIdOrNull(id: Long) = repository.findByIdOrNull(id)

    fun findById(id: Long) = findByIdOrNull(id) ?: throw NotFoundException(id)

    fun update(id: Long, updated: Project): Project? {
        val project = findById(id)
        val duplicated = repository.findByName(updated.name)
        if (duplicated != null && duplicated.id != id) {
            throw BadRequestException("Project already exists")
        }

        if (
            project.name == updated.name &&
            project.description == updated.description &&
            project.status == updated.status
        ) {
            return null
        }

        project.name = updated.name
        project.description = updated.description
        project.status = updated.status
        return repository.save(project)
            .also { log.info("Project {} updated.", it.id) }
    }

    fun delete(id: Long): Boolean {
        val project = findById(id)
        repository.delete(project)
        log.warn("Project {} deleted.", project.id)
        return true
    }

    fun addTask(projectId: Long, taskId: Long): Boolean {
        val project = findById(projectId)
        val task = taskService.findById(taskId)
        if (task.project?.id == project.id) return false

        task.project = project
        project.tasks.add(task)
        taskService.save(task)
        log.info("Task {} added to project {}.", task.id, project.id)
        return true
    }

    fun removeTask(projectId: Long, taskId: Long): Boolean {
        val project = findById(projectId)
        val task = taskService.findById(taskId)
        if (task.project?.id != project.id) return false

        task.project = null
        project.tasks.remove(task)
        taskService.save(task)
        log.warn("Task {} removed from project {}.", task.id, project.id)
        return true
    }

    companion object {
        val log = LoggerFactory.getLogger(ProjectService::class.java)

        private fun toNameSort(sortDir: String?): Sort {
            val direction = when ((sortDir ?: "ASC").uppercase()) {
                "ASC" -> Sort.Direction.ASC
                "DESC" -> Sort.Direction.DESC
                else -> throw BadRequestException("Unknown sort dir $sortDir")
            }

            return Sort.by(direction, "name")
        }
    }
}
