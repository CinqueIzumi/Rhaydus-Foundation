package nl.rhaydus.designsystem.share

import androidx.compose.runtime.Composable
import kotlinx.coroutines.CoroutineDispatcher

interface TextFileShare {
    suspend fun share(
        fileName: String,
        text: String,
    ): ShareOutcome
}

@Composable
expect fun rememberTextFileShare(
    androidFileProviderAuthority: String,
    ioDispatcher: CoroutineDispatcher,
): TextFileShare
