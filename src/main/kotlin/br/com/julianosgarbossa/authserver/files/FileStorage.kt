package br.com.julianosgarbossa.authserver.files

interface FileStorage {
    fun save(path: String, content: ByteArray, contentType: String)
    fun urlFor(path: String): String
}