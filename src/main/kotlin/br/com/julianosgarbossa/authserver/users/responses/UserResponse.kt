package br.com.julianosgarbossa.authserver.users.responses

import br.com.julianosgarbossa.authserver.users.User

data class UserResponse(
    val id: Long,
    val name: String,
    val email: String
) {
    constructor(user: User) : this(user.id!!, user.name, user.email)
}

