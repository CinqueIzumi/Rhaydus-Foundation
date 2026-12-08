package nl.rhaydus.designsystem.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class IosTextFileShare(
    private val presenter: UIViewController,
    private val ioDispatcher: CoroutineDispatcher,
) : TextFileShare {
    override suspend fun share(
        fileName: String,
        text: String,
    ): ShareOutcome {
        val path = NSTemporaryDirectory() + fileName

        val written = withContext(ioDispatcher) {
            NSString.create(string = text).writeToFile(
                path = path,
                atomically = true,
                encoding = NSUTF8StringEncoding,
                error = null,
            )
        }

        if (written.not()) return ShareOutcome.Failure(reason = "Failed to write $fileName")

        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                val activityController = UIActivityViewController(
                    activityItems = listOf(NSURL.fileURLWithPath(path)),
                    applicationActivities = null,
                )

                activityController.completionWithItemsHandler = { _, completed, _, _ ->
                    continuation.resume(if (completed) ShareOutcome.Shared else ShareOutcome.Cancelled)
                }

                val topmost = topmostController(presenter)

                if (topmost == null || topmost.isBeingDismissed() || topmost.isBeingPresented()) {
                    continuation.resume(ShareOutcome.Failure(reason = "No view controller can present the share sheet"))
                    return@suspendCancellableCoroutine
                }

                activityController.popoverPresentationController?.let { popover ->
                    val sourceView = topmost.view

                    popover.sourceView = sourceView

                    popover.sourceRect = sourceView.bounds.useContents {
                        CGRectMake(
                            x = origin.x + size.width / 2,
                            y = origin.y + size.height / 2,
                            width = 0.0,
                            height = 0.0,
                        )
                    }

                    popover.permittedArrowDirections = 0UL
                }

                continuation.invokeOnCancellation {
                    dispatch_async(dispatch_get_main_queue()) {
                        activityController.dismissViewControllerAnimated(
                            flag = true,
                            completion = null,
                        )
                    }
                }

                topmost.presentViewController(
                    activityController,
                    animated = true,
                    completion = null,
                )
            }
        }
    }
}

private fun topmostController(root: UIViewController): UIViewController? {
    var current: UIViewController? = root

    while (current?.presentedViewController != null) {
        current = current.presentedViewController
    }

    return current
}

@Composable
actual fun rememberTextFileShare(
    androidFileProviderAuthority: String,
    ioDispatcher: CoroutineDispatcher,
): TextFileShare {
    val presenter = LocalUIViewController.current

    return remember(presenter, ioDispatcher) {
        IosTextFileShare(
            presenter = presenter,
            ioDispatcher = ioDispatcher,
        )
    }
}
