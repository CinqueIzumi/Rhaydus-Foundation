package app.feature.domain.usecase

import android.content.IntentSender

class UseCase(val sender: IntentSender) {
    fun run(context: android.content.Context) = context.startIntentSender(
        sender,
        null,
        0,
        0,
        0,
    )
}
