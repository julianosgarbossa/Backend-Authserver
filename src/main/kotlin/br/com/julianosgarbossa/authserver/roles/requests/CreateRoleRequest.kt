package br.com.julianosgarbossa.authserver.roles.requests

import br.com.julianosgarbossa.authserver.roles.Role
import jakarta.validation.constraints.NotBlank

data class CreateRoleRequest(
    @NotBlank
    val name: String?,

    @NotBlank
    val description: String?,
) {
    fun toRole() = Role(
        name = name!!,
        description = description!!
    )
}
