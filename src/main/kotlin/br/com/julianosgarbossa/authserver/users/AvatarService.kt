package br.com.julianosgarbossa.authserver.users

import br.com.julianosgarbossa.authserver.files.FileStorage
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.imageio.ImageIO

@Service
class AvatarService(private val storage: FileStorage) {
    private val client = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    fun createAvatarFor(user: User): String {
        val id = requireNotNull(user.id) { "User must be saved before creating an avatar" }
        val image = downloadGravatar(user.email) ?: downloadUiAvatar(user.name)
        val png = convertToPng(image)
        val path = "$ROOT/$id/avatar.png"

        storage.save(path, png, "image/png")
        log.info("Avatar for user {} saved at {}", id, path)
        return path
    }

    fun urlFor(path: String) = storage.urlFor(path)

    private fun downloadGravatar(email: String): ByteArray? {
        val hash = sha256(email.trim().lowercase())
        val url = "https://gravatar.com/avatar/$hash?s=256&r=g&d=404"
        val response = getImage(url)

        if (response == null) {
            log.info("No Gravatar found for {}", email)
        }

        return response
    }

    private fun downloadUiAvatar(name: String): ByteArray {
        val encodedName = URLEncoder.encode(name.ifBlank { "User" }, StandardCharsets.UTF_8)
        val url = "https://ui-avatars.com/api/?name=$encodedName&size=256&format=png"
        return getImage(url) ?: error("Unable to generate avatar using UI Avatars")
    }

    private fun getImage(url: String): ByteArray? {
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Accept", "image/png,image/jpeg,image/*")
            .GET()
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofByteArray())
        val contentType = response.headers().firstValue("content-type").orElse("")

        return response.body()
            .takeIf { response.statusCode() in 200..299 }
            ?.takeIf { contentType.startsWith("image/") }
    }

    private fun convertToPng(image: ByteArray): ByteArray {
        val bufferedImage = ImageIO.read(ByteArrayInputStream(image))
            ?: error("Downloaded avatar is not a supported image")

        return ByteArrayOutputStream().use {
            ImageIO.write(bufferedImage, "png", it)
            it.toByteArray()
        }
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val ROOT = "avatars"
        private val log = LoggerFactory.getLogger(AvatarService::class.java)
    }
}
