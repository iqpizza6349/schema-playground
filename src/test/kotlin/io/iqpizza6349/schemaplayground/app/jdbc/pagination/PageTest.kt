package io.iqpizza6349.schemaplayground.app.jdbc.pagination

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class PageTest {

    @Nested
    @DisplayName("totalPages 계산")
    inner class TotalPagesTest {

        @Test
        @DisplayName("전체 요소가 0개면 totalPages는 0")
        fun zeroElementsReturnsZeroPages() {
            val page = Page<String>(emptyList(), PageRequest(0, 10), 0)
            assertThat(page.totalPages).isEqualTo(0)
        }

        @Test
        @DisplayName("요소가 페이지 크기와 정확히 일치하면 1페이지")
        fun exactlySizeElementsReturnsOnePage() {
            val page = Page<String>(listOf("a", "b", "c"), PageRequest(0, 3), 3)
            assertThat(page.totalPages).isEqualTo(1)
        }

        @Test
        @DisplayName("요소가 페이지 크기보다 1개 더 많으면 2페이지")
        fun oneMoreThanSizeReturnsTwoPages() {
            val page = Page<String>(listOf("a", "b", "c"), PageRequest(0, 3), 4)
            assertThat(page.totalPages).isEqualTo(2)
        }

        @Test
        @DisplayName("요소가 페이지 크기보다 작으면 1페이지")
        fun lessThanSizeReturnsOnePage() {
            val page = Page<String>(listOf("a", "b"), PageRequest(0, 5), 2)
            assertThat(page.totalPages).isEqualTo(1)
        }

        @Test
        @DisplayName("여러 페이지에 걸친 데이터")
        fun multiplePages() {
            val page = Page<String>(listOf("a", "b"), PageRequest(0, 10), 25)
            assertThat(page.totalPages).isEqualTo(3)
        }
    }

    @Nested
    @DisplayName("isFirst / isLast")
    inner class FirstLastTest {

        @Test
        @DisplayName("첫 페이지인 경우 isFirst=true")
        fun firstPageIsFirst() {
            val page = Page<String>(listOf("a"), PageRequest(0, 10), 30)
            assertThat(page.isFirst).isTrue()
            assertThat(page.isLast).isFalse()
        }

        @Test
        @DisplayName("마지막 페이지인 경우 isLast=true")
        fun lastPageIsLast() {
            val page = Page<String>(listOf("a"), PageRequest(2, 10), 25)
            assertThat(page.isFirst).isFalse()
            assertThat(page.isLast).isTrue()
        }

        @Test
        @DisplayName("하나의 페이지만 있는 경우 isFirst=true, isLast=true")
        fun singlePageIsBothFirstAndLast() {
            val page = Page<String>(listOf("a", "b", "c"), PageRequest(0, 10), 3)
            assertThat(page.isFirst).isTrue()
            assertThat(page.isLast).isTrue()
        }

        @Test
        @DisplayName("중간 페이지인 경우 isFirst=false, isLast=false")
        fun middlePageIsNeitherFirstNorLast() {
            val page = Page<String>(listOf("a"), PageRequest(1, 10), 30)
            assertThat(page.isFirst).isFalse()
            assertThat(page.isLast).isFalse()
        }
    }

    @Nested
    @DisplayName("hasNext / hasPrevious")
    inner class HasNextPreviousTest {

        @Test
        @DisplayName("다음 페이지가 있는 경우 hasNext=true")
        fun hasNextWhenNotLast() {
            val page = Page<String>(listOf("a"), PageRequest(0, 10), 30)
            assertThat(page.hasNext).isTrue()
        }

        @Test
        @DisplayName("마지막 페이지인 경우 hasNext=false")
        fun hasNoNextWhenLast() {
            val page = Page<String>(listOf("a"), PageRequest(2, 10), 25)
            assertThat(page.hasNext).isFalse()
        }

        @Test
        @DisplayName("이전 페이지가 있는 경우 hasPrevious=true")
        fun hasPreviousWhenNotFirst() {
            val page = Page<String>(listOf("a"), PageRequest(1, 10), 30)
            assertThat(page.hasPrevious).isTrue()
        }

        @Test
        @DisplayName("첫 페이지인 경우 hasPrevious=false")
        fun hasNoPreviousWhenFirst() {
            val page = Page<String>(listOf("a"), PageRequest(0, 10), 30)
            assertThat(page.hasPrevious).isFalse()
        }
    }

    @Nested
    @DisplayName("map 변환")
    inner class MapTest {

        @Test
        @DisplayName("content를 다른 타입으로 변환한다")
        fun mapsContentToAnotherType() {
            val page = Page(listOf(1, 2, 3), PageRequest(0, 10), 3)
            val mapped = page.map { it.toString() }

            assertThat(mapped.content).containsExactly("1", "2", "3")
            assertThat(mapped.totalElements).isEqualTo(3)
            assertThat(mapped.pageRequest).isEqualTo(page.pageRequest)
        }

        @Test
        @DisplayName("빈 페이지도 변환 가능하다")
        fun mapsEmptyPage() {
            val page = Page<Int>(emptyList(), PageRequest(0, 10), 0)
            val mapped = page.map { it.toString() }

            assertThat(mapped.content).isEmpty()
            assertThat(mapped.isEmpty).isTrue()
        }
    }

    @Nested
    @DisplayName("empty 팩토리 메서드")
    inner class EmptyTest {

        @Test
        @DisplayName("기본 pageRequest로 빈 페이지를 생성한다")
        fun createsEmptyPageWithDefaultRequest() {
            val page = Page.empty<String>()

            assertThat(page.content).isEmpty()
            assertThat(page.totalElements).isEqualTo(0)
            assertThat(page.totalPages).isEqualTo(0)
            assertThat(page.isEmpty).isTrue()
        }

        @Test
        @DisplayName("지정된 pageRequest로 빈 페이지를 생성한다")
        fun createsEmptyPageWithSpecifiedRequest() {
            val pageRequest = PageRequest(5, 20)
            val page = Page.empty<String>(pageRequest)

            assertThat(page.content).isEmpty()
            assertThat(page.pageRequest).isEqualTo(pageRequest)
        }
    }

    @Nested
    @DisplayName("nextPageRequest / previousPageRequest")
    inner class PageRequestNavigationTest {

        @Test
        @DisplayName("다음 페이지 요청을 생성한다")
        fun createsNextPageRequest() {
            val page = Page<String>(listOf("a"), PageRequest(1, 10), 30)
            val next = page.nextPageRequest()

            assertThat(next).isNotNull
            assertThat(next?.page).isEqualTo(2)
            assertThat(next?.size).isEqualTo(10)
        }

        @Test
        @DisplayName("마지막 페이지에서는 nextPageRequest가 null")
        fun nextPageRequestIsNullWhenLast() {
            val page = Page<String>(listOf("a"), PageRequest(2, 10), 25)
            assertThat(page.nextPageRequest()).isNull()
        }

        @Test
        @DisplayName("이전 페이지 요청을 생성한다")
        fun createsPreviousPageRequest() {
            val page = Page<String>(listOf("a"), PageRequest(2, 10), 30)
            val prev = page.previousPageRequest()

            assertThat(prev).isNotNull
            assertThat(prev?.page).isEqualTo(1)
            assertThat(prev?.size).isEqualTo(10)
        }

        @Test
        @DisplayName("첫 페이지에서는 previousPageRequest가 null")
        fun previousPageRequestIsNullWhenFirst() {
            val page = Page<String>(listOf("a"), PageRequest(0, 10), 30)
            assertThat(page.previousPageRequest()).isNull()
        }
    }

    @Nested
    @DisplayName("기타 속성")
    inner class OtherPropertiesTest {

        @Test
        @DisplayName("number는 현재 페이지 번호를 반환한다")
        fun numberReturnsCurrentPageNumber() {
            val page = Page<String>(listOf("a"), PageRequest(3, 10), 50)
            assertThat(page.number).isEqualTo(3)
        }

        @Test
        @DisplayName("size는 페이지 크기를 반환한다")
        fun sizeReturnsPageSize() {
            val page = Page<String>(listOf("a"), PageRequest(0, 15), 50)
            assertThat(page.size).isEqualTo(15)
        }

        @Test
        @DisplayName("numberOfElements는 현재 페이지의 요소 수를 반환한다")
        fun numberOfElementsReturnsContentSize() {
            val page = Page<String>(listOf("a", "b", "c"), PageRequest(0, 10), 50)
            assertThat(page.numberOfElements).isEqualTo(3)
        }

        @Test
        @DisplayName("hasContent는 content가 있으면 true")
        fun hasContentWhenNotEmpty() {
            val page = Page<String>(listOf("a"), PageRequest(0, 10), 1)
            assertThat(page.hasContent).isTrue()
        }

        @Test
        @DisplayName("hasContent는 content가 없으면 false")
        fun hasNoContentWhenEmpty() {
            val page = Page<String>(emptyList(), PageRequest(0, 10), 0)
            assertThat(page.hasContent).isFalse()
        }
    }
}
