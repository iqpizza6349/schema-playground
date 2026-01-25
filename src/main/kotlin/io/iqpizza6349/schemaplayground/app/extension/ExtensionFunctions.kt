package io.iqpizza6349.schemaplayground.app.extension

import javax.servlet.http.HttpServletRequest

fun hash(vararg fields: Any?) : Int {
    return fields.fold(0) { acc, any ->
        (acc * 31) + any.hashCode()
    }
}

fun HttpServletRequest.getClientIp() : String {
    val clientIp = this.getHeader("X-Client-IP")
    if (!clientIp.isNullOrBlank()) {
        return clientIp.trim()
    }

    val forwardedFor = this.getHeader("X-Forwarded-For")
    return forwardedFor?.split(",")?.firstOrNull()?.trim()
        ?: this.remoteAddr
}

/**
 * 프로젝트 이름을 안전한 스키마 이름으로 변환
 * - 특수문자 제거
 * - 공백을 언더스코어로 변환
 * - 소문자로 통일
 */
fun sanitizeSchemaName(projectName: String): String {
    return projectName
        .lowercase()
        .replace(Regex("[^a-z0-9_]"), "_")
        .replace(Regex("_+"), "_")
        .trim('_')
        .ifEmpty { "default_schema" }
}
