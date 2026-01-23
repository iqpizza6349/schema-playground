package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.component.support.H2DDLGenerator
import io.iqpizza6349.schemaplayground.data.component.support.PostgresDDLGenerator
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.springframework.stereotype.Component

@Component
class DDLGeneratorFactory {

    fun getGenerator(dialect: DatabaseDialect): DDLGenerator {
        return when (dialect) {
            DatabaseDialect.H2 -> H2DDLGenerator()
            DatabaseDialect.POSTGRESQL -> PostgresDDLGenerator()
            DatabaseDialect.ORACLE -> throw UnsupportedOperationException("Oracle dialect is not yet supported")
        }
    }

}
