package com.goldencrust.app.data.network

import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.common.toApiError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class ApiCallTest {
    @Test
    fun successResultIsReturnedAsIs() = runTest {
        assertEquals(42, apiCall { 42 })
    }

    @Test
    fun apiExceptionPassesThroughUnchanged() = runTest {
        val original = ApiException(ApiError.NotFound)

        val thrown = assertFailsWith<ApiException> { apiCall<Unit> { throw original } }

        assertSame(original, thrown)
    }

    @Test
    fun serializationExceptionBecomesUnknown() = runTest {
        val thrown = assertFailsWith<ApiException> {
            apiCall<Unit> { throw SerializationException("bad json") }
        }

        assertEquals(ApiError.Unknown, thrown.error)
    }

    @Test
    fun otherExceptionsBecomeNetwork() = runTest {
        val thrown = assertFailsWith<ApiException> {
            apiCall<Unit> { throw RuntimeException("timeout") }
        }

        assertEquals(ApiError.Network, thrown.error)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        assertFailsWith<CancellationException> {
            apiCall<Unit> { throw CancellationException("cancelled") }
        }
    }

    @Test
    fun throwableToApiErrorFallsBackToUnknown() {
        assertEquals(ApiError.Server, ApiException(ApiError.Server).toApiError())
        assertEquals(ApiError.Unknown, IllegalStateException().toApiError())
    }
}