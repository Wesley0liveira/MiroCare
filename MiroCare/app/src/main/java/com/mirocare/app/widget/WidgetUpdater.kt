package com.mirocare.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

/**
 * Utilitario para forcar a atualizacao do widget sempre que houver
 * mudanca relevante (medicamento administrado, novo medicamento, etc).
 * Chame WidgetUpdater.atualizar(context) apos qualquer alteracao que
 * afete o "proximo medicamento".
 */
object WidgetUpdater {
    suspend fun atualizar(context: Context) {
        MiroCareWidget().updateAll(context)
    }
}
