package br.com.julianosgarbossa.authserver.users

import br.com.julianosgarbossa.authserver.exceptions.BadRequestException
import br.com.julianosgarbossa.authserver.exceptions.NotFoundException
import br.com.julianosgarbossa.authserver.exceptions.UnauthorizedException
import br.com.julianosgarbossa.authserver.roles.RoleRepository
import br.com.julianosgarbossa.authserver.security.Jwt
import br.com.julianosgarbossa.authserver.users.responses.LoginResponse
import br.com.julianosgarbossa.authserver.users.responses.UserResponse
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    val repository: UserRepository,
    val roleRepository: RoleRepository,
    val jwt: Jwt,
    val avatarService: AvatarService,
) {
    @Transactional
    fun inset(user: User): User {
        if (repository.findByEmail(user.email) != null) {
            throw BadRequestException("User already exists")
        }
        val saved = repository.save(user)
        saved.avatar = avatarService.createAvatarFor(saved)
        return repository.save(saved)
            .also { log.info("User {} added with avatar.", it.id) }
    }

    fun findAll(sortDir: SortDir) = when (sortDir) {
        SortDir.ASC -> repository.findAll(Sort.by("name").ascending())
        SortDir.DESC -> repository.findAll(Sort.by("name").descending())
    }

    fun findByRole(roleName: String) = repository.findByRole(roleName.uppercase())

    fun findByIdOrNull(id: Long) = repository.findByIdOrNull(id)

    fun findById(id: Long) = findByIdOrNull(id) ?: throw NotFoundException(id)

    fun delete(id: Long): Boolean {
        val user = findById(id)
        if (user.isAdmin() && repository.findByRole("ADMIN").size == 1) {
            throw BadRequestException("Cannot delete the last administrator!")
        }
        repository.delete(user)
        log.warn("User {} deleted.", user.id)
        return true
    }

    fun update(id: Long, name: String): User? {
        val user = findById(id)
        if (user.name == name) {
            return null
        }
        user.name = name
        repository.save(user)
        return user
    }

    @Transactional
    fun resetAvatar(id: Long): User {
        val user = findById(id)
        user.avatar = avatarService.createAvatarFor(user)
        return repository.save(user)
            .also { log.info("Avatar for user {} regenerated.", it.id) }
    }

    fun addRole(id: Long, roleName: String): Boolean {
        val upperRole = roleName.uppercase()
        val user = findById(id)
        if (user.roles.any { it.name == upperRole }) return false

        val role = roleRepository.findByName(upperRole) ?: throw BadRequestException("Role $upperRole not found")

        user.roles.add(role)
        repository.save(user)
        log.info("Role {} granted to user {}", upperRole, user.id)
        return true
    }

    fun login(email: String, password: String): LoginResponse {
        val user = repository.findByEmail(email) ?: throw UnauthorizedException("User not found")
        if (user.password != password) {
            throw UnauthorizedException("Wrong password")
        }
        log.info("User {} logged in.", user.id)
        return LoginResponse(token = jwt.createToken(user), toResponse(user))
    }

    fun toResponse(user: User) = UserResponse(
        user,
        user.avatar
            .takeIf { it.isNotBlank() }
            ?.let { avatarService.urlFor(it) }
            ?: ""
    )

    companion object {
        val log = LoggerFactory.getLogger(UserService::class.java)
    }
}
