package com.udaychugh.snappyrulerset.tools

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntSize

class RulerTool() {

    fun drawRulers(drawScope: DrawScope, size: IntSize) {
        val rulerThickness = 40f
        val tickSpacing = 10f
        val majorTickEvery = 50f

        android.graphics.Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 20f
        }

        with(drawScope) {
            drawRect(
                color = Color(0xFFE0E0E0),
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(size.width.toFloat(), rulerThickness)
            )

            drawRect(
                color = Color(0xFFE0E0E0),
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(rulerThickness, size.height.toFloat())
            )

            var x = rulerThickness
            while (x < size.width) {
                val isMajor = ((x - rulerThickness) % majorTickEvery == 0f)
                drawLine(
                    color = Color.Black,
                    start = Offset(x, 0f),
                    end = Offset(x, if (isMajor) rulerThickness else rulerThickness / 2),
                    strokeWidth = 1f
                )
                x += tickSpacing
            }

            var y = rulerThickness
            while (y < size.height) {
                val isMajor = ((y - rulerThickness) % majorTickEvery == 0f)
                drawLine(
                    color = Color.Black,
                    start = Offset(0f, y),
                    end = Offset(if (isMajor) rulerThickness else rulerThickness / 2, y),
                    strokeWidth = 1f
                )
                y += tickSpacing
            }
        }
    }
}
