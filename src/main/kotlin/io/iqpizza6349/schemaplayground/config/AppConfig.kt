package io.iqpizza6349.schemaplayground.config

import io.iqpizza6349.schemaplayground.app.resolver.DefaultRequestContextResolver
import org.springframework.context.annotation.Configuration
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class AppConfig : WebMvcConfigurer {

    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers.add(DefaultRequestContextResolver())
    }
}
