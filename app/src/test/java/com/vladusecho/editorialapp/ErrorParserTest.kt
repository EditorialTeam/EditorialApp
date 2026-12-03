package com.vladusecho.editorialapp

import com.vladusecho.editorialapp.core.common.AppResult
import com.vladusecho.editorialapp.core.common.ErrorParser
import com.vladusecho.editorialapp.core.datastore.UserRole
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ErrorParserTest {

    @Test
    fun `parses ACCOUNT_STILL_PENDING error from backend json`() {
        val json = """{"code":"ACCOUNT_STILL_PENDING","message":"Account is still pending","errors":null}"""
        val body = json.toResponseBody("application/json".toMediaType())
        val ex = HttpException(Response.error<Any>(401, body))

        val error = ErrorParser.fromThrowable(ex)
        assertEquals("ACCOUNT_STILL_PENDING", error.code)
        assertEquals(401, error.httpStatus)
        assertTrue(error.message.contains("активируется"))
    }

    @Test
    fun `parses IOException as network error`() {
        val error = ErrorParser.fromThrowable(IOException("timeout"))
        assertTrue(error.isNetworkError)
        assertTrue(error.message.contains("Нет соединения"))
    }

    @Test
    fun `UserRole maps backend roles with or without prefix`() {
        assertEquals(UserRole.USER, UserRole.fromString("USER"))
        assertEquals(UserRole.AUTHOR, UserRole.fromString("ROLE_AUTHOR"))
        assertEquals(UserRole.EDITOR, UserRole.fromString("editor"))
        assertEquals(UserRole.ADMIN, UserRole.fromString("ADMIN"))
        assertEquals(UserRole.USER, UserRole.fromString(null))
    }
}
