package io.iqpizza6349.schemaplayground.app.interfaces

import io.iqpizza6349.schemaplayground.app.context.RequestContext

sealed class Response(
    status: ResponseStatus,
    val message: String,
    requestContext: RequestContext
) {
    val status: String = status.code
    val clientIp: String = requestContext.clientIp
}

enum class ResponseStatus(
    val code: String
) {
    SUCCESS("success"),
    FAIL("fail"),
}

class SuccessResponse<T : Any?>(
    val result: T,
    message: String = "Request was successfully processed",
    requestContext: RequestContext
): Response(
    status = ResponseStatus.SUCCESS,
    message = message,
    requestContext = requestContext
)

class FailResponse(
    errorCode: String,
    errorMessage: String,
    debugMessage: String = errorMessage,
    requestContext: RequestContext
): Response(
    status = ResponseStatus.FAIL,
    message = errorMessage,
    requestContext = requestContext
) {
    val error: Map<String, Any> = mutableMapOf(
        "errorCode" to errorCode,
        "debugMessage" to debugMessage,
    )
}
