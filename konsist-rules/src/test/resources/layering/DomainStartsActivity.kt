package app.feature.domain.usecase

import android.content.Context
import android.content.Intent

class UseCase(val context: Context) {
    fun run() = context.startActivity(Intent())
}
