package com.cuban.sirilauncher.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class ConnectivityInterceptor(
    private val context: Context,
    private val prefsRepository: LauncherPreferencesRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()

        val onlyAiUsesMobileData = runBlocking {
            prefsRepository.onlyAiUsesMobileDataFlow.first()
        }

        if (onlyAiUsesMobileData && isMobileDataActive()) {
            // Block all network requests except OpenRouter Chat API
            if (!url.contains("openrouter.ai/api/v1/chat/completions")) {
                throw IOException("Mobile data is restricted to AI Chat only.")
            }
        }

        return chain.proceed(request)
    }

    private fun isMobileDataActive(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }
}
