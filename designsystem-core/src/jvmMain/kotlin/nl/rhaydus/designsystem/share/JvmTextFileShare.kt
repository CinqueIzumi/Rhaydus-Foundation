package nl.rhaydus.designsystem.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.swing.JFileChooser

internal class JvmTextFileShare(
    private val ioDispatcher: CoroutineDispatcher,
) : TextFileShare {
    override suspend fun share(
        fileName: String,
        text: String,
    ): ShareOutcome {
        val target = withContext(Dispatchers.Main) { chooseSaveFile(fileName) }
            ?: return ShareOutcome.Cancelled

        return withContext(ioDispatcher) {
            runCatching {
                target.writeText(text)

                ShareOutcome.Shared
            }.getOrElse { ShareOutcome.Failure(reason = "Failed to write $fileName") }
        }
    }

    private fun chooseSaveFile(fileName: String): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Save $fileName"
            selectedFile = File(fileName)
        }

        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null

        return chooser.selectedFile
    }
}

@Composable
actual fun rememberTextFileShare(
    androidFileProviderAuthority: String,
    ioDispatcher: CoroutineDispatcher,
): TextFileShare = remember(ioDispatcher) { JvmTextFileShare(ioDispatcher = ioDispatcher) }
