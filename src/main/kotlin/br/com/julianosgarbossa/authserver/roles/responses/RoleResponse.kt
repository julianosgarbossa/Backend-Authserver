package br.com.julianosgarbossa.authserver.roles.responses

import br.com.julianosgarbossa.authserver.roles.Role

data class RoleResponse(
    val name: String,
    val description: String,
) {
    constructor(role: Role) : this(role.name, role.description)
}