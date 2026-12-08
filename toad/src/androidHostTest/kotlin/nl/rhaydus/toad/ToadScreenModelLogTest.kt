package nl.rhaydus.toad

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import nl.rhaydus.common.AppLog
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ToadScreenModelLogTest {
    private object TestState : UiState

    private object TestEvent : UiEvent

    private object TestVariables : LocalVariables

    private class TestDependencies(override val mainDispatcher: CoroutineDispatcher) : ActionDependencies() {
        override val coroutineScope = CoroutineScope(mainDispatcher)
    }

    private object NoCollectors : Collector<TestState, TestEvent, TestDependencies, TestVariables> {
        override suspend fun onLaunch(
            scope: ActionScope<TestState, TestEvent, TestVariables>,
            dependencies: TestDependencies,
        ) = Unit
    }

    private class TappedAction : UiAction<TestDependencies, TestState, TestEvent, TestVariables> {
        override suspend fun execute(
            dependencies: TestDependencies,
            scope: ActionScope<TestState, TestEvent, TestVariables>,
        ) = Unit
    }

    private class LoggedScreenModel :
        ToadScreenModel<TestState, TestEvent, TestDependencies, NoCollectors, TestVariables>(
            initialState = TestState,
            initialLocalVariables = TestVariables,
            initializers = emptyList(),
        ) {
        override val dependencies = TestDependencies(mainDispatcher = Dispatchers.Main)

        fun onTap() = dispatch(TappedAction())
    }

    private val messages = mutableListOf<String>()

    private val writer = object : LogWriter() {
        override fun log(
            severity: Severity,
            message: String,
            tag: String,
            throwable: Throwable?,
        ) {
            messages += message
        }
    }

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())

        AppLog.install(
            tag = "Test",
            debug = false,
            writers = listOf(writer),
        )
    }

    @AfterEach
    fun tearDown() {
        AppLog.install(
            tag = "Test",
            debug = false,
        )

        Dispatchers.resetMain()
    }

    @Nested
    inner class Dispatch {
        @Test
        fun `logs the screen model start and each dispatched action by class name`() {
            // ----- Arrange -----
            val screenModel = LoggedScreenModel()

            // ----- Act -----
            screenModel.onTap()

            // ----- Assert -----
            messages shouldBe listOf(
                "LoggedScreenModel › start",
                "LoggedScreenModel › TappedAction",
            )
        }
    }
}
