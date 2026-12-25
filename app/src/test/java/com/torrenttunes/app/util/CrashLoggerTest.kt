package com.torrenttunes.app.util

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CrashLoggerTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `trace identifies the crashing thread and includes the exception and its stack`() {
        val error = IllegalStateException("player stopped").apply {
            stackTrace = arrayOf(StackTraceElement("Player", "start", "Player.kt", 42))
        }

        val trace = CrashLogger.format(Thread("audio-worker"), error)

        assertTrue(trace.contains("thread : audio-worker"))
        assertTrue(trace.contains("java.lang.IllegalStateException: player stopped"))
        assertTrue(trace.contains("at Player.start(Player.kt:42)"))
    }

    @Test
    fun `a fresh reader can recover the last crash until it is cleared`() {
        val log = CrashLogFile(temp.root)
        val file = File(temp.root, "crash.log")
        assertNull(log.read())

        log.write("previous crash")
        log.write("new crash\nsecond line")
        assertEquals("new crash\nsecond line", file.readText())

        val nextLaunch = CrashLogFile(temp.root)
        assertEquals("new crash\nsecond line", nextLaunch.read())
        nextLaunch.clear()
        assertFalse(file.exists())
        assertNull(nextLaunch.read())
    }
}
