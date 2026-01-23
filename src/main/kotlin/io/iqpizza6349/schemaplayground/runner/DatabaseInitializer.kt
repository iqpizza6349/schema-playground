package io.iqpizza6349.schemaplayground.runner

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component
import javax.sql.DataSource

@Component
class DatabaseInitializer(
    @param:Qualifier("metadataDataSource") private val metadata: DataSource,
    @param:Qualifier("sandboxDataSource") private val sandbox: DataSource
) : ApplicationRunner {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments?) {
        // 1. metadata DataSource 연결 확인
        metadata.connection.use { conn ->
            logger.info("Metadata DB 연결 성공: {}", conn.metaData.url)
        }

        // 2. sandbox DataSource 연결 확인
        sandbox.connection.use { conn ->
            logger.info("Sandbox DB 연결 성공: {}", conn.metaData.url)
        }
    }
}