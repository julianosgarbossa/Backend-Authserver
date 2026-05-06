package br.com.julianosgarbossa.authserver.users.requests

import br.com.julianosgarbossa.authserver.users.User
import jakarta.validation.constraints.NotBlank

data class UpdateUserRequest(
    @NotBlank
    val name: String?
)
