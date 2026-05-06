package br.com.julianosgarbossa.authserver

import br.com.julianosgarbossa.authserver.roles.Role
import br.com.julianosgarbossa.authserver.roles.RoleRepository
import br.com.julianosgarbossa.authserver.users.User
import br.com.julianosgarbossa.authserver.users.UserRepository
import org.springframework.context.ApplicationListener
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.stereotype.Component

@Component
class Bootstrapper(val userRepository: UserRepository, val roleRepository: RoleRepository) : ApplicationListener<ContextRefreshedEvent> {
    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        val adminRole = roleRepository.findByName("ADMIN") ?:
        roleRepository.save(Role(name = "ADMIN", description = "Adiministrador de Sistema"))
            .also {
                roleRepository.save(Role(name = "PREMIUM", description = "Usuário Premium"))
            }
        if (userRepository.findByRole("ADMIN").isEmpty()) {
            val admin = User(name = "Juliano",
                email = "juliano@gmail.com",
                password = "teste123")
            admin.roles.add(adminRole)
            userRepository.save(admin)
        }
    }
}
