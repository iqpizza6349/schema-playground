package io.iqpizza6349.schemaplayground.app.context

import io.iqpizza6349.schemaplayground.app.extension.hash
import org.springframework.stereotype.Component

open class RequestContext(
    open val clientIp: String
) {

    override fun equals(other: Any?): Boolean {
        return this === other || (
                other is RequestContext
                        && clientIp == other.clientIp
                )
    }

    override fun hashCode(): Int = hash(clientIp)
}

@Component
class RequestContextHolder {
    fun getClientIp(): String = LOCAL.get()?.clientIp ?: "0:0:0:0:0:0:0:1"

    companion object {
        const val UNKNOWN_IP = "UNKNOWN IP"
        private val LOCAL = ThreadLocal<RequestContext>()

        fun remove() {
            LOCAL.remove()
        }

        fun set(clientIp: String) {
            LOCAL.set(RequestContext(clientIp))
        }

        fun get(): RequestContext {
            return LOCAL.get() ?: RequestContext(UNKNOWN_IP)
        }
    }
}
