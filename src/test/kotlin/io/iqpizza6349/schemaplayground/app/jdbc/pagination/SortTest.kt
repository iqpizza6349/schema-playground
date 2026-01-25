package io.iqpizza6349.schemaplayground.app.jdbc.pagination

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SortTest {

    @Nested
    @DisplayName("toOrderByClause SQL 생성")
    inner class ToOrderByClauseTest {

        @Test
        @DisplayName("단일 정렬 조건")
        fun singleOrder() {
            val sort = Sort.by("name", Sort.Direction.ASC)
            assertThat(sort.toOrderByClause()).isEqualTo("ORDER BY name ASC")
        }

        @Test
        @DisplayName("DESC 정렬")
        fun descOrder() {
            val sort = Sort.by("createdAt", Sort.Direction.DESC)
            assertThat(sort.toOrderByClause()).isEqualTo("ORDER BY created_at DESC")
        }

        @Test
        @DisplayName("다중 정렬 조건")
        fun multipleOrders() {
            val sort = Sort.by(
                Sort.Order("name", Sort.Direction.ASC),
                Sort.Order("createdAt", Sort.Direction.DESC)
            )
            assertThat(sort.toOrderByClause()).isEqualTo("ORDER BY name ASC, created_at DESC")
        }

        @Test
        @DisplayName("정렬 조건이 없으면 빈 문자열")
        fun emptyOrdersReturnsEmptyString() {
            val sort = Sort.unsorted()
            assertThat(sort.toOrderByClause()).isEmpty()
        }
    }

    @Nested
    @DisplayName("camelCase -> snake_case 변환")
    inner class CamelToSnakeCaseTest {

        @Test
        @DisplayName("camelCase를 snake_case로 변환")
        fun convertsToSnakeCase() {
            val sort = Sort.by("createdAt", Sort.Direction.ASC)
            assertThat(sort.toOrderByClause()).contains("created_at")
        }

        @Test
        @DisplayName("여러 단어의 camelCase")
        fun multiWordCamelCase() {
            val sort = Sort.by("lastModifiedDate", Sort.Direction.ASC)
            assertThat(sort.toOrderByClause()).contains("last_modified_date")
        }

        @Test
        @DisplayName("이미 소문자인 경우 변환하지 않음")
        fun alreadyLowercase() {
            val sort = Sort.by("name", Sort.Direction.ASC)
            assertThat(sort.toOrderByClause()).contains("name")
        }

        @Test
        @DisplayName("단일 대문자")
        fun singleUppercase() {
            val sort = Sort.by("userId", Sort.Direction.ASC)
            assertThat(sort.toOrderByClause()).contains("user_id")
        }
    }

    @Nested
    @DisplayName("팩토리 메서드")
    inner class FactoryMethodsTest {

        @Test
        @DisplayName("by(vararg orders)로 생성")
        fun createWithVarargOrders() {
            val sort = Sort.by(
                Sort.Order("a", Sort.Direction.ASC),
                Sort.Order("b", Sort.Direction.DESC)
            )
            assertThat(sort.orders).hasSize(2)
        }

        @Test
        @DisplayName("by(property, direction)로 단일 정렬 생성")
        fun createWithPropertyAndDirection() {
            val sort = Sort.by("name", Sort.Direction.DESC)
            assertThat(sort.orders).hasSize(1)
            assertThat(sort.orders[0].property).isEqualTo("name")
            assertThat(sort.orders[0].direction).isEqualTo(Sort.Direction.DESC)
        }

        @Test
        @DisplayName("by(property)로 기본 ASC 정렬 생성")
        fun createWithPropertyDefaultsToAsc() {
            val sort = Sort.by("name")
            assertThat(sort.orders[0].direction).isEqualTo(Sort.Direction.ASC)
        }

        @Test
        @DisplayName("unsorted()로 빈 정렬 생성")
        fun createUnsorted() {
            val sort = Sort.unsorted()
            assertThat(sort.orders).isEmpty()
        }
    }

    @Nested
    @DisplayName("Order 클래스")
    inner class OrderTest {

        @Test
        @DisplayName("toSql()로 SQL 조각 생성")
        fun toSqlGeneratesFragment() {
            val order = Sort.Order("userName", Sort.Direction.DESC)
            assertThat(order.toSql()).isEqualTo("user_name DESC")
        }

        @Test
        @DisplayName("기본 direction은 ASC")
        fun defaultDirectionIsAsc() {
            val order = Sort.Order("name")
            assertThat(order.direction).isEqualTo(Sort.Direction.ASC)
        }
    }

    @Nested
    @DisplayName("Direction enum")
    inner class DirectionTest {

        @Test
        @DisplayName("ASC 값이 존재")
        fun ascExists() {
            assertThat(Sort.Direction.ASC.name).isEqualTo("ASC")
        }

        @Test
        @DisplayName("DESC 값이 존재")
        fun descExists() {
            assertThat(Sort.Direction.DESC.name).isEqualTo("DESC")
        }
    }
}
