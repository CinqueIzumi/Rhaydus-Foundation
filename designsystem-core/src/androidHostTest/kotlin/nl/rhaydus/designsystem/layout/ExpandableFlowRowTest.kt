package nl.rhaydus.designsystem.layout

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExpandableFlowRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `drops the trailing item without a crash when the items shrink`() {
        // ----- Arrange -----
        var items by mutableStateOf(listOf("Fantasy", "Horror", "Romance"))

        composeRule.setContent {
            Labels(items = items)
        }

        // ----- Act -----
        items = listOf("Fantasy", "Horror")
        composeRule.waitForIdle()

        // ----- Assert -----
        composeRule.onNodeWithText("Romance").assertDoesNotExist()
        composeRule.onNodeWithText("Fantasy").assertExists()
        composeRule.onNodeWithText("Horror").assertExists()
    }
}

@Composable
private fun Labels(items: List<String>) {
    ExpandableFlowRow(
        items = items,
        key = { it },
    ) { item ->
        Text(text = item)
    }
}
