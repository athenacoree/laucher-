package com.cuban.sirilauncher

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.cuban.sirilauncher.api.ConnectivityInterceptor
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import kotlinx.coroutines.flow.flowOf
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import java.io.IOException

class ConnectivityInterceptorTest {

    private lateinit var mockContext: Context
    private lateinit var mockPrefs: LauncherPreferencesRepository
    private lateinit var mockCM: ConnectivityManager
    private lateinit var mockNetwork: Network
    private lateinit var mockCapabilities: NetworkCapabilities

    @Before
    fun setUp() {
        mockContext = mock(Context::class.java)
        mockPrefs = mock(LauncherPreferencesRepository::class.java)
        mockCM = mock(ConnectivityManager::class.java)
        mockNetwork = mock(Network::class.java)
        mockCapabilities = mock(NetworkCapabilities::class.java)

        `when`(mockContext.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(mockCM)
        `when`(mockCM.activeNetwork).thenReturn(mockNetwork)
        `when`(mockCM.getNetworkCapabilities(mockNetwork)).thenReturn(mockCapabilities)
    }

    class FakeChain(private val request: Request) : Interceptor.Chain {
        override fun request(): Request = request
        override fun proceed(request: Request): Response {
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(ResponseBody.create(null, ""))
                .build()
        }
        override fun connection(): Connection? = null
        override fun call(): Call = mock(Call::class.java)
        override fun connectTimeoutMillis(): Int = 0
        override fun withConnectTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = 0
        override fun withReadTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 0
        override fun withWriteTimeout(timeout: Int, unit: java.util.concurrent.TimeUnit): Interceptor.Chain = this
    }

    @Test
    fun testAllowAllWhenNotRestricted() {
        `when`(mockPrefs.onlyAiUsesMobileDataFlow).thenReturn(flowOf(false))
        val request = Request.Builder().url("https://example.com/api").build()
        val chain = FakeChain(request)

        val interceptor = ConnectivityInterceptor(mockContext, mockPrefs)
        val response = interceptor.intercept(chain)
        assertNotNull(response)
    }

    @Test
    fun testAllowAiOnMobileData() {
        `when`(mockPrefs.onlyAiUsesMobileDataFlow).thenReturn(flowOf(true))
        `when`(mockCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)).thenReturn(true)
        val request = Request.Builder().url("https://openrouter.ai/api/v1/chat/completions").build()
        val chain = FakeChain(request)

        val interceptor = ConnectivityInterceptor(mockContext, mockPrefs)
        val response = interceptor.intercept(chain)
        assertNotNull(response)
    }

    @Test(expected = IOException::class)
    fun testBlockNonAiOnMobileData() {
        `when`(mockPrefs.onlyAiUsesMobileDataFlow).thenReturn(flowOf(true))
        `when`(mockCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)).thenReturn(true)
        val request = Request.Builder().url("https://example.com/api").build()
        val chain = FakeChain(request)

        val interceptor = ConnectivityInterceptor(mockContext, mockPrefs)
        interceptor.intercept(chain)
    }
}
