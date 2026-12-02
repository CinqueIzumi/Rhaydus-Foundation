package nl.rhaydus.common

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class AppLogTest {
    private data class Line(
        val severity: Severity,
        val tag: String,
        val message: String,
        val throwable: Throwable?,
    )

    private class RecordingWriter : LogWriter() {
        val lines = mutableListOf<Line>()

        override fun log(
            severity: Severity,
            message: String,
            tag: String,
            throwable: Throwable?,
        ) {
            lines += Line(
                severity = severity,
                tag = tag,
                message = message,
                throwable = throwable,
            )
        }
    }

    private val writer = RecordingWriter()

    @AfterEach
    fun tearDown() {
        AppLog.install(
            tag = "Test",
            debug = false,
        )
    }

    @Nested
    inner class Install {
        @Test
        fun `hands every line to the given writers while console output is off`() {
            // ----- Arrange -----
            val failure = IllegalStateException("boom")

            AppLog.install(
                tag = "Test",
                debug = false,
                writers = listOf(writer),
            )

            // ----- Act -----
            AppLog.i("started")
            AppLog.w("slow")

            AppLog.e(
                throwable = failure,
                message = "failed",
            )

            // ----- Assert -----
            writer.lines shouldBe listOf(
                Line(
                    severity = Severity.Info,
                    tag = "Test",
                    message = "started",
                    throwable = null,
                ),
                Line(
                    severity = Severity.Warn,
                    tag = "Test",
                    message = "slow",
                    throwable = null,
                ),
                Line(
                    severity = Severity.Error,
                    tag = "Test",
                    message = "failed",
                    throwable = failure,
                ),
            )
        }

        @Test
        fun `drops the writers of an earlier install`() {
            // ----- Arrange -----
            AppLog.install(
                tag = "Test",
                debug = false,
                writers = listOf(writer),
            )

            AppLog.install(
                tag = "Test",
                debug = false,
            )

            // ----- Act -----
            AppLog.w("unheard")

            // ----- Assert -----
            writer.lines.shouldBeEmpty()
        }
    }
}
