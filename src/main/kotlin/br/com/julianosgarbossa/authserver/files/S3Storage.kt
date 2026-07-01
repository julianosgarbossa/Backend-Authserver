package br.com.julianosgarbossa.authserver.files

import com.amazonaws.auth.EnvironmentVariableCredentialsProvider
import com.amazonaws.services.s3.AmazonS3
import com.amazonaws.services.s3.AmazonS3ClientBuilder
import com.amazonaws.services.s3.model.ObjectMetadata
import org.springframework.stereotype.Component
import java.io.ByteArrayInputStream

@Component
class S3Storage : FileStorage {
    private val region = System.getenv("AWS_REGION") ?: "us-east-1"
    private val bucket = System.getenv("AWS_S3_BUCKET") ?: "juliano-authserver-avatars"
    private val publicPrefix = System.getenv("AWS_S3_PUBLIC_PREFIX")
        ?: "https://$bucket.s3.$region.amazonaws.com"

    private val s3: AmazonS3 = AmazonS3ClientBuilder.standard()
        .withRegion(region)
        .withCredentials(EnvironmentVariableCredentialsProvider())
        .build()

    override fun save(path: String, content: ByteArray, contentType: String) {
        val normalizedPath = path.trimStart('/')

        val metadata = ObjectMetadata().apply {
            this.contentType = contentType
            this.contentLength = content.size.toLong()
        }

        ByteArrayInputStream(content).use { input ->
            s3.putObject(bucket, normalizedPath, input, metadata)
        }
    }

    override fun urlFor(path: String): String {
        val normalizedPath = path.trimStart('/')
        return "$publicPrefix/$normalizedPath"
    }
}