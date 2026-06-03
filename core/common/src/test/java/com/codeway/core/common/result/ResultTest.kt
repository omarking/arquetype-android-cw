package com.codeway.core.common.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultTest {

    @Test
    fun `Success should hold data`() {
        val result: Result<String> = Result.Success("hello")
        assertTrue(result is Result.Success)
        assertEquals("hello", (result as Result.Success).data)
    }

    @Test
    fun `Error should hold exception`() {
        val exception = AppException.NetworkError()
        val result: Result<String> = Result.Error(exception)
        assertTrue(result is Result.Error)
        assertEquals(exception, (result as Result.Error).exception)
    }

    @Test
    fun `map should transform Success data`() {
        val result: Result<Int> = Result.Success(5)
        val mapped = result.map { it * 2 }
        assertEquals(10, (mapped as Result.Success).data)
    }

    @Test
    fun `map should pass through Error`() {
        val error: Result<Int> = Result.Error(AppException.NetworkError())
        val mapped = error.map { it * 2 }
        assertTrue(mapped is Result.Error)
    }

    @Test
    fun `getOrNull should return data on Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrNull())
    }

    @Test
    fun `getOrNull should return null on Error`() {
        val result: Result<String> = Result.Error(AppException.UnknownError())
        assertNull(result.getOrNull())
    }

    @Test
    fun `getOrDefault should return data on Success`() {
        val result: Result<String> = Result.Success("real")
        assertEquals("real", result.getOrDefault("default"))
    }

    @Test
    fun `getOrDefault should return default on Error`() {
        val result: Result<String> = Result.Error(AppException.UnknownError())
        assertEquals("default", result.getOrDefault("default"))
    }

    @Test
    fun `onSuccess should invoke action on Success`() {
        var captured = ""
        val result: Result<String> = Result.Success("test")
        result.onSuccess { captured = it }
        assertEquals("test", captured)
    }

    @Test
    fun `onSuccess should not invoke action on Error`() {
        var invoked = false
        val result: Result<String> = Result.Error(AppException.UnknownError())
        result.onSuccess { invoked = true }
        assertEquals(false, invoked)
    }

    @Test
    fun `onError should invoke action on Error`() {
        var captured: AppException? = null
        val exception = AppException.NetworkError()
        val result: Result<String> = Result.Error(exception)
        result.onError { captured = it }
        assertEquals(exception, captured)
    }
}
