package br.com.julianosgarbossa.authserver.users.requests

import br.com.julianosgarbossa.authserver.users.User
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class CreateUserRequest(
    @NotBlank
    val name: String?,

    @NotBlank
    @Email
    val email: String?,

    @Pattern(regexp = "[a-zA-Z0-9_]{4,}")
    val password: String?,
) {
    fun toUser() = User(
        name = name!!,
        email = email ?: "",
        password = password ?: "")
}
