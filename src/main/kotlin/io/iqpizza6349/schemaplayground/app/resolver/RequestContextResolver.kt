package io.iqpizza6349.schemaplayground.app.resolver

import io.iqpizza6349.schemaplayground.app.context.RequestContext
import io.iqpizza6349.schemaplayground.app.context.RequestContextHolder
import io.iqpizza6349.schemaplayground.app.extension.getClientIp
import org.springframework.context.annotation.Profile
import org.springframework.core.MethodParameter
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import javax.servlet.http.HttpServletRequest

interface RequestContextResolver : HandlerMethodArgumentResolver

@Profile("!test")
@Component
class DefaultRequestContextResolver : RequestContextResolver {
    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return RequestContext::class.java.isAssignableFrom(parameter.parameterType)
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any {
        val httpServletRequest = webRequest.nativeRequest as HttpServletRequest
        val clientIp = httpServletRequest.getClientIp()
        RequestContextHolder.set(clientIp)

        return when(parameter.parameterType) {
            RequestContext::class.java -> RequestContext(clientIp)
            else -> throw IllegalArgumentException("Unsupported parameter type: ${parameter.parameterType}")
        }
    }
}
