package com.mirocare.app.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/**
 * Receiver do widget MiroCare. O sistema Android usa esta classe (declarada
 * no AndroidManifest) para instanciar e atualizar o widget na tela inicial.
 */
class MiroCareWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MiroCareWidget()
}
