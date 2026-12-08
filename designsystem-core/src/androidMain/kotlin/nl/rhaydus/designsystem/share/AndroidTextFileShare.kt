package nl.rhaydus.designsystem.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

internal class AndroidTextFileShare(
    private val context: Context,
    private val androidFileProviderAuthority: String,
    private val ioDispatcher: CoroutineDispatcher,
) : TextFileShare {
    override suspend fun share(
        fileName: String,
        text: String,
    ): ShareOutcome {
        val file = withContext(ioDispatcher) {
            runCatching {
                File(
                    File(
                        context.cacheDir,
                        TEXT_SHARE_FOLDER,
                    ).apply { mkdirs() },
                    fileName,
                ).apply { writeText(text) }
            }.getOrNull()
        } ?: return ShareOutcome.Failure(reason = "Failed to write $fileName")

        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                androidFileProviderAuthority,
                file,
            )

            val send = Intent(Intent.ACTION_SEND).apply {
                type = TEXT_MIME_TYPE

                putExtra(
                    Intent.EXTRA_STREAM,
                    uri,
                )

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    fileName,
                )

                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(
                send,
                null,
            ).apply {
                putExtra(
                    Intent.EXTRA_INITIAL_INTENTS,
                    viewIntentsFor(uri = uri),
                )
            }

            context.startActivity(chooser)

            ShareOutcome.Shared
        }.getOrElse { ShareOutcome.Failure(reason = "$it") }
    }

    private fun viewIntentsFor(uri: Uri): Array<Intent> {
        val view = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                uri,
                TEXT_MIME_TYPE,
            )

            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        return context.packageManager
            .queryIntentActivities(
                view,
                0,
            )
            .map { viewer ->
                Intent(view).setClassName(
                    viewer.activityInfo.packageName,
                    viewer.activityInfo.name,
                )
            }
            .toTypedArray()
    }

    private companion object {
        const val TEXT_SHARE_FOLDER = "share/text"
        const val TEXT_MIME_TYPE = "text/plain"
    }
}

@Composable
actual fun rememberTextFileShare(
    androidFileProviderAuthority: String,
    ioDispatcher: CoroutineDispatcher,
): TextFileShare {
    val context = LocalContext.current

    return remember(context, androidFileProviderAuthority, ioDispatcher) {
        AndroidTextFileShare(
            context = context,
            androidFileProviderAuthority = androidFileProviderAuthority,
            ioDispatcher = ioDispatcher,
        )
    }
}
