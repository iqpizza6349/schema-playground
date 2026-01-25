package io.iqpizza6349.schemaplayground.data.component

import io.iqpizza6349.schemaplayground.data.component.support.H2DDLGenerator
import io.iqpizza6349.schemaplayground.data.component.support.PostgresDDLGenerator
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class DDLGeneratorFactoryTest {

    private lateinit var factory: DDLGeneratorFactory

    @BeforeEach
    fun setUp() {
        factory = DDLGeneratorFactory()
    }

    @Test
    @DisplayName("H2 dialect에 대해 H2DDLGenerator를 반환한다")
    fun returnsH2GeneratorForH2Dialect() {
        val generator = factory.getGenerator(DatabaseDialect.H2)
        assertThat(generator).isInstanceOf(H2DDLGenerator::class.java)
    }

    @Test
    @DisplayName("POSTGRESQL dialect에 대해 PostgresDDLGenerator를 반환한다")
    fun returnsPostgresGeneratorForPostgresDialect() {
        val generator = factory.getGenerator(DatabaseDialect.POSTGRESQL)
        assertThat(generator).isInstanceOf(PostgresDDLGenerator::class.java)
    }

    @Test
    @DisplayName("ORACLE dialect에 대해 UnsupportedOperationException을 발생시킨다")
    fun throwsExceptionForOracleDialect() {
        assertThatThrownBy { factory.getGenerator(DatabaseDialect.ORACLE) }
            .isInstanceOf(UnsupportedOperationException::class.java)
            .hasMessageContaining("Oracle dialect is not yet supported")
    }

    @Test
    @DisplayName("호출할 때마다 새 인스턴스를 반환한다")
    fun returnsNewInstanceEachTime() {
        val generator1 = factory.getGenerator(DatabaseDialect.H2)
        val generator2 = factory.getGenerator(DatabaseDialect.H2)
        assertThat(generator1).isNotSameAs(generator2)
    }
}
