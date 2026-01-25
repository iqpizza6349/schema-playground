package io.iqpizza6349.schemaplayground.app.jdbc.pagination

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PageRequestTest {

    @Nested
    @DisplayName("offset 계산")
    inner class OffsetTest {

        @Test
        @DisplayName("page 0일 때 offset은 0")
        fun pageZeroHasZeroOffset() {
            val request = PageRequest(0, 10)
            assertThat(request.offset).isEqualTo(0)
        }

        @Test
        @DisplayName("page * size로 offset 계산")
        fun offsetIsPageTimesSize() {
            val request = PageRequest(2, 15)
            assertThat(request.offset).isEqualTo(30)
        }

        @Test
        @DisplayName("큰 페이지 번호에서도 올바른 offset")
        fun largePageNumberHasCorrectOffset() {
            val request = PageRequest(100, 50)
            assertThat(request.offset).isEqualTo(5000)
        }
    }

    @Nested
    @DisplayName("유효성 검증")
    inner class ValidationTest {

        @Test
        @DisplayName("page가 음수면 예외 발생")
        fun negativePageThrowsException() {
            assertThatThrownBy { PageRequest(-1, 10) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Page must be >= 0")
        }

        @Test
        @DisplayName("size가 0이면 예외 발생")
        fun zeroSizeThrowsException() {
            assertThatThrownBy { PageRequest(0, 0) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Size must be > 0")
        }

        @Test
        @DisplayName("size가 음수면 예외 발생")
        fun negativeSizeThrowsException() {
            assertThatThrownBy { PageRequest(0, -1) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Size must be > 0")
        }

        @Test
        @DisplayName("size가 MAX_SIZE를 초과하면 예외 발생")
        fun sizeLargerThanMaxThrowsException() {
            assertThatThrownBy { PageRequest(0, PageRequest.MAX_SIZE + 1) }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Size must be <= ${PageRequest.MAX_SIZE}")
        }

        @Test
        @DisplayName("size가 MAX_SIZE와 같으면 정상 생성")
        fun sizeEqualToMaxIsValid() {
            val request = PageRequest(0, PageRequest.MAX_SIZE)
            assertThat(request.size).isEqualTo(PageRequest.MAX_SIZE)
        }
    }

    @Nested
    @DisplayName("팩토리 메서드")
    inner class FactoryMethodsTest {

        @Test
        @DisplayName("of(page, size)로 생성")
        fun createWithOf() {
            val request = PageRequest.of(5, 20)
            assertThat(request.page).isEqualTo(5)
            assertThat(request.size).isEqualTo(20)
            assertThat(request.sort).isNull()
        }

        @Test
        @DisplayName("of(page, size, sort)로 정렬과 함께 생성")
        fun createWithOfAndSort() {
            val sort = Sort.by("name", Sort.Direction.DESC)
            val request = PageRequest.of(1, 10, sort)

            assertThat(request.page).isEqualTo(1)
            assertThat(request.size).isEqualTo(10)
            assertThat(request.sort).isEqualTo(sort)
        }

        @Test
        @DisplayName("first()로 첫 페이지 요청 생성")
        fun createFirstPage() {
            val request = PageRequest.first()
            assertThat(request.page).isEqualTo(0)
            assertThat(request.size).isEqualTo(PageRequest.DEFAULT_SIZE)
        }

        @Test
        @DisplayName("first(size)로 지정된 크기의 첫 페이지 요청 생성")
        fun createFirstPageWithSize() {
            val request = PageRequest.first(50)
            assertThat(request.page).isEqualTo(0)
            assertThat(request.size).isEqualTo(50)
        }
    }

    @Nested
    @DisplayName("기본값")
    inner class DefaultsTest {

        @Test
        @DisplayName("기본 생성자는 page=0, size=DEFAULT_SIZE")
        fun defaultConstructor() {
            val request = PageRequest()
            assertThat(request.page).isEqualTo(0)
            assertThat(request.size).isEqualTo(PageRequest.DEFAULT_SIZE)
        }

        @Test
        @DisplayName("DEFAULT_SIZE는 20")
        fun defaultSizeIs20() {
            assertThat(PageRequest.DEFAULT_SIZE).isEqualTo(20)
        }

        @Test
        @DisplayName("MAX_SIZE는 100")
        fun maxSizeIs100() {
            assertThat(PageRequest.MAX_SIZE).isEqualTo(100)
        }
    }
}
