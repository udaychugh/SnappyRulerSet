package com.udaychugh.snappyrulerset.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import kotlin.math.min

data class RenderState(
    val shapes: List<Shape> = emptyList(),
)

data class InteractionState(
    val pan: Offset = Offset.Zero,
    val scale: Float = 1f,
    val selectedTool: ToolType = ToolType.FREEHAND,
    val snappingEnabled: Boolean = true
)

sealed class Shape {
    abstract fun draw(drawScope: DrawScope, color: Color)

    data class LineSeg(val a: Offset, val b: Offset) : Shape() {
        override fun draw(drawScope: DrawScope, color: Color) {
            with(drawScope) {
                drawLine(color = color, start = a, end = b, strokeWidth = 2f)
            }
        }
    }

    data class FreePath(val points: List<Offset>) : Shape() {
        override fun draw(drawScope: DrawScope, color: Color) {
            if (points.size < 2) return
            with(drawScope) {
                val p = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                }
                drawPath(p, color = color, style = Stroke(width = 2f))
            }
        }
    }

    data class Rectangle(val start: Offset, val end: Offset) : Shape() {
        override fun draw(drawScope: DrawScope, color: Color) {
            with(drawScope) {
                val topLeft = Offset(
                    x = min(start.x, end.x),
                    y = min(start.y, end.y)
                )
                val size = Size(
                    width = abs(start.x - end.x),
                    height = abs(start.y - end.y)
                )
                drawRect(color = color, topLeft = topLeft, size = size, style = Stroke(width = 2f))
            }
        }
    }

    data class Circle(val start: Offset, val radius: Float) : Shape() {
        override fun draw(drawScope: DrawScope, color: Color) {
            with(drawScope) {
                drawCircle(color = color, center = start, radius = radius, style = Stroke(width = 2f))
            }
        }
    }
}

enum class ToolType { FREEHAND, LINE, RECTANGLE, CIRCLE }
