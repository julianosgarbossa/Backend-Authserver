package br.com.julianosgarbossa.authserver.tasks

import br.com.julianosgarbossa.authserver.tasks.requests.CreateTaskRequest
import br.com.julianosgarbossa.authserver.tasks.responses.TaskResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tasks")
class TaskController(val taskService: TaskService) {
    @SecurityRequirement(name = "jwt-auth")
    @PostMapping
    fun insert(@RequestBody @Valid task: CreateTaskRequest) =
        taskService.insert(task.toTask())
            .let { TaskResponse(it) }
            .let { ResponseEntity.status(HttpStatus.CREATED).body(it) }

    @GetMapping
    fun list() =
        taskService.findAll()
            .map { TaskResponse(it) }
            .let { ResponseEntity.ok(it) }
}
