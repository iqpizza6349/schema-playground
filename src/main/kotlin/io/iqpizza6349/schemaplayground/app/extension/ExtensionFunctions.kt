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
