package com.vladusecho.editorialapp.core.common

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

@Serializable
data class ApiErrorDto(
    val code: String? = null,
    val message: String? = null,
    val errors: Map<String, String>? = null
)

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(
        val message: String,
        val code: String? = null,
        val httpStatus: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val isNetworkError: Boolean = false
    ) : AppResult<Nothing>
}

object ErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun fromThrowable(t: Throwable): AppResult.Error {
        return when (t) {
            is HttpException -> {
                val status = t.code()
                val rawBody = t.response()?.errorBody()?.string()
                val parsed = rawBody?.let {
                    runCatching { json.decodeFromString<ApiErrorDto>(it) }.getOrNull()
                }
                val code = parsed?.code
                val msg = mapErrorMessage(code, status, parsed?.message)
                AppResult.Error(
                    message = msg,
                    code = code,
                    httpStatus = status,
                    fieldErrors = parsed?.errors ?: emptyMap(),
                    isNetworkError = false
                )
            }
            is IOException -> AppResult.Error(
                message = "Нет соединения с сервером. Проверьте интернет.",
                isNetworkError = true
            )
            else -> AppResult.Error(
                message = t.localizedMessage ?: "Неизвестная ошибка"
            )
        }
    }

    private fun mapErrorMessage(code: String?, status: Int, fallback: String?): String {
        return when (code) {
            "INVALID_CREDENTIALS" -> "Неверный email или пароль"
            "ACCOUNT_STILL_PENDING" -> "Профиль ещё активируется, попробуйте через пару секунд"
            "BANNED_ACCOUNT" -> "Аккаунт заблокирован администратором"
            "INVALID_REFRESH_TOKEN" -> "Сессия истекла. Войдите снова"
            "CONFLICT" -> "Такой email или имя пользователя уже заняты"
            "INVALID_CODE" -> "Неверный код подтверждения. Попробуйте ещё раз"
            "CODE_NOT_SENT" -> "Не удалось отправить код или исчерпаны попытки"
            "CODE_EXPIRED" -> "Срок действия кода истёк. Запросите новый код"
            "TIMED_OUT" -> "Превышено число попыток. Попробуйте позже"
            "NOT_ENOUGH_RIGHTS" -> "Недостаточно прав для этого действия"
            "INCORRECT_ARTICLE_STATUS" -> "Действие недоступно для текущего статуса статьи"
            "ILLEGAL_COMMENT_STATE" -> "Комментарий уже удалён или недоступен"
            "INVALID_FILE_REQUEST", "FAULTY_FILE" -> "Некорректный файл (допустимы JPG, PNG, GIF, WebP до 10 МБ)"
            "FILE_UPLOAD_FAILED" -> "Не удалось загрузить файл на сервер"
            "NOT_FOUND", "USER_NOT_FOUND", "ACCOUNT_NOT_FOUND" -> "Запрашиваемый объект не найден"
            else -> when {
                !fallback.isNullOrBlank() -> fallback
                status == 401 -> "Требуется авторизация"
                status == 403 -> "Доступ запрещён"
                status == 404 -> "Не найдено"
                status >= 500 -> "Ошибка сервера ($status)"
                else -> "Ошибка запроса ($status)"
            }
        }
    }
}

inline fun <T> runCatchingAppResult(block: () -> T): AppResult<T> {
    return try {
        AppResult.Success(block())
    } catch (t: Throwable) {
        if (t is kotlinx.coroutines.CancellationException) throw t
        ErrorParser.fromThrowable(t)
    }
}
