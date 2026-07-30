package com.cuban.sirilauncher

import android.content.Context
import com.cuban.sirilauncher.ai.CommandParser
import com.cuban.sirilauncher.repository.LauncherPreferencesRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*

class CommandParserTest {

    private lateinit var mockContext: Context
    private lateinit var mockPrefs: LauncherPreferencesRepository
    private lateinit var commandParser: CommandParser

    @Before
    fun setUp() {
        mockContext = mock(Context::class.java)
        mockPrefs = mock(LauncherPreferencesRepository::class.java)

        // Setup mock flows
        `when`(mockPrefs.aiSystemPromptFlow).thenReturn(flowOf("Siri system prompt"))
        `when`(mockPrefs.isDarkModeFlow).thenReturn(flowOf(false))

        commandParser = CommandParser(mockContext, mockPrefs)
    }

    @Test
    fun testBatteryCommandMatching() = runBlocking {
        // Battery commands should trigger local results
        val batteryResult = commandParser.parseAndExecute("bateria")
        assertNotNull("Battery command should match", batteryResult)
        assertEquals("local", batteryResult?.source)
    }

    @Test
    fun testThemeCommandMatching() = runBlocking {
        val darkResult = commandParser.parseAndExecute("modo oscuro")
        assertNotNull("Theme command should match", darkResult)
        assertEquals("local", darkResult?.source)
    }

    @Test
    fun testUtilityMatching() = runBlocking {
        val mathResult = commandParser.parseAndExecute("calculadora 10 + 20")
        assertNotNull("Math utility should match", mathResult)
        assertEquals("local", mathResult?.source)
        assertTrue(mathResult?.text?.contains("30") == true)
    }

    @Test
    fun testNonMatchingFallback() = runBlocking {
        val nonMatch = commandParser.parseAndExecute("quien es el presidente de cuba")
        assertNull("Non-matching queries should fallback to online mode", nonMatch)
    }
}
