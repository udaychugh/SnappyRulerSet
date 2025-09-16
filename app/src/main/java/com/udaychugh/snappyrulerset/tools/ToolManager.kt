package com.udaychugh.snappyrulerset.tools

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntSize

class ToolManager() {
    private val ruler = RulerTool()

    fun drawOverlay(drawScope: DrawScope, intSize: IntSize) {
        ruler.drawRulers(drawScope, intSize)
    }
}
