package com.sumuptool.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ResultTest {

    @Test
    fun successHoldsValue() {
        val r = Result.success(42)
        assertTrue(r is Result.Success)
        assertEquals(42, (r as Result.Success).value)
    }

    @Test
    fun failureHoldsError() {
        val r: Result<Int> = Result.failure(AppError.Auth("nope"))
        assertTrue(r is Result.Failure)
        assertEquals("nope", (r as Result.Failure).error.message)
    }

    @Test
    fun mapPreservesValue() {
        val r: Result<Int> = Result.success(2).map { it * 21 }
        assertEquals(42, r.valueOrNull())
    }

    @Test
    fun mapPreservesFailure() {
        val r: Result<Int> = Result.failure<Int>(AppError.NotFound()).map { it * 21 }
        assertNull(r.valueOrNull())
    }

    @Test
    fun catchingWrapsExceptions() {
        val r: Result<Int> = Result.catching { throw RuntimeException("boom") }
        assertTrue(r is Result.Failure)
        assertEquals("boom", (r as Result.Failure).error.message)
    }

    @Test
    fun onSuccessCallbackRuns() {
        var seen = 0
        Result.success(7).onSuccess { seen = it }
        assertEquals(7, seen)
    }

    @Test
    fun onFailureCallbackRuns() {
        var seen = "none"
        Result.failure<Int>(AppError.Validation("bad")).onFailure { seen = it.message }
        assertEquals("bad", seen)
    }

    @Test
    fun getOrElseReturnsFallback() {
        val r: Result<Int> = Result.failure(AppError.NotFound())
        assertEquals(-1, r.getOrElse { -1 })
    }
}