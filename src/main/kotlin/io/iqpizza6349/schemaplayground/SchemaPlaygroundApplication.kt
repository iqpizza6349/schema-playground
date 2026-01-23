package io.iqpizza6349.schemaplayground

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SchemaPlaygroundApplication

fun main(args: Array<String>) {
    runApplication<SchemaPlaygroundApplication>(*args)
}
