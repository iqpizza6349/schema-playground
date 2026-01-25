package io.iqpizza6349.schemaplayground.app.extension

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ExtensionFunctionsTest {

    @Nested
    @DisplayName("sanitizeSchemaName")
    inner class SanitizeSchemaNameTest {

        @Test
        @DisplayName("소문자로 변환한다")
        fun convertsToLowercase() {
            val result = sanitizeSchemaName("MyProject")
            assertThat(result).isEqualTo("myproject")
        }

        @Test
        @DisplayName("특수문자를 언더스코어로 변환한다")
        fun replacesSpecialCharactersWithUnderscore() {
            val result = sanitizeSchemaName("my-project@test!")
            assertThat(result).isEqualTo("my_project_test")
        }

        @Test
        @DisplayName("공백을 언더스코어로 변환한다")
        fun replacesSpacesWithUnderscore() {
            val result = sanitizeSchemaName("my project name")
            assertThat(result).isEqualTo("my_project_name")
        }

        @Test
        @DisplayName("연속된 언더스코어를 하나로 병합한다")
        fun mergesConsecutiveUnderscores() {
            val result = sanitizeSchemaName("my--project__test")
            assertThat(result).isEqualTo("my_project_test")
        }

        @Test
        @DisplayName("앞뒤 언더스코어를 제거한다")
        fun trimsLeadingAndTrailingUnderscores() {
            val result = sanitizeSchemaName("_my_project_")
            assertThat(result).isEqualTo("my_project")
        }

        @Test
        @DisplayName("복합 케이스를 올바르게 처리한다")
        fun handlesComplexCase() {
            val result = sanitizeSchemaName("  My--Project @@ Test!  ")
            assertThat(result).isEqualTo("my_project_test")
        }

        @Test
        @DisplayName("빈 문자열은 default_schema를 반환한다")
        fun returnsDefaultSchemaForEmptyString() {
            val result = sanitizeSchemaName("")
            assertThat(result).isEqualTo("default_schema")
        }

        @Test
        @DisplayName("특수문자만 있는 경우 default_schema를 반환한다")
        fun returnsDefaultSchemaForSpecialCharsOnly() {
            val result = sanitizeSchemaName("@#$%^&")
            assertThat(result).isEqualTo("default_schema")
        }

        @Test
        @DisplayName("숫자는 유지한다")
        fun preservesNumbers() {
            val result = sanitizeSchemaName("project123test")
            assertThat(result).isEqualTo("project123test")
        }

        @Test
        @DisplayName("이미 유효한 스키마명은 소문자로만 변환한다")
        fun keepsValidSchemaNameInLowercase() {
            val result = sanitizeSchemaName("valid_schema_name")
            assertThat(result).isEqualTo("valid_schema_name")
        }
    }

    @Nested
    @DisplayName("hash")
    inner class HashTest {

        @Test
        @DisplayName("동일한 입력에 대해 동일한 해시를 반환한다")
        fun returnsSameHashForSameInputs() {
            val hash1 = hash("test", 123, true)
            val hash2 = hash("test", 123, true)
            assertThat(hash1).isEqualTo(hash2)
        }

        @Test
        @DisplayName("다른 입력에 대해 다른 해시를 반환한다")
        fun returnsDifferentHashForDifferentInputs() {
            val hash1 = hash("test", 123)
            val hash2 = hash("test", 456)
            assertThat(hash1).isNotEqualTo(hash2)
        }

        @Test
        @DisplayName("null 값을 포함해도 처리한다")
        fun handlesNullValues() {
            val hash1 = hash("test", null, 123)
            val hash2 = hash("test", null, 123)
            assertThat(hash1).isEqualTo(hash2)
        }

        @Test
        @DisplayName("빈 입력에 대해 0을 반환한다")
        fun returnsZeroForEmptyInput() {
            val result = hash()
            assertThat(result).isEqualTo(0)
        }

        @Test
        @DisplayName("입력 순서가 다르면 다른 해시를 반환한다")
        fun orderMatters() {
            val hash1 = hash("a", "b")
            val hash2 = hash("b", "a")
            assertThat(hash1).isNotEqualTo(hash2)
        }
    }
}
