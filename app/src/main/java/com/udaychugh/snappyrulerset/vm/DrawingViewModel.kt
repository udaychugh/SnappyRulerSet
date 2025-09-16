package com.udaychugh.snappyrulerset.vm

import android.graphics.*
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import android.os.Environment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import com.udaychugh.snappyrulerset.model.InteractionState
import com.udaychugh.snappyrulerset.model.RenderState
import com.udaychugh.snappyrulerset.model.Shape
import com.udaychugh.snappyrulerset.tools.ToolManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.Stack
import androidx.core.graphics.createBitmap
import com.udaychugh.snappyrulerset.model.ToolType

class DrawingViewModel : ViewModel() {
    private val _renderState = MutableStateFlow(RenderState())
    val renderState: StateFlow<RenderState> = _renderState.asStateFlow()

    private val _interactionState = MutableStateFlow(InteractionState())
    val interactionState: StateFlow<InteractionState> = _interactionState.asStateFlow()

    private val _activePath = MutableStateFlow<Shape?>(null)
    val activePath: StateFlow<Shape?> = _activePath.asStateFlow()

    private val _downloadImage = MutableStateFlow<Boolean?>(false)
    val downloadImage: StateFlow<Boolean?> = _downloadImage.asStateFlow()

    private val toolManager = ToolManager()

    private val undoStack: Stack<List<Shape>> = Stack()
    private val redoStack: Stack<List<Shape>> = Stack()

    var dragStart: Offset? = null

    fun startPath(offsetCanvas: Offset) {
        dragStart = offsetCanvas
        when (_interactionState.value.selectedTool) {
            ToolType.FREEHAND -> {
                _activePath.value = Shape.FreePath(points = listOf(offsetCanvas))
            }
            ToolType.LINE -> {
                _activePath.value = Shape.LineSeg(offsetCanvas, offsetCanvas)
            }
            ToolType.RECTANGLE, ToolType.CIRCLE -> {
                _activePath.value = null // Will be created in extendPath
            }
        }
    }

    fun extendPath(offsetCanvas: Offset) {
        val tool = _interactionState.value.selectedTool
        when (tool) {
            ToolType.FREEHAND -> {
                val cur = _activePath.value as? Shape.FreePath
                if (cur != null) {
                    val newPoints = cur.points + offsetCanvas
                    _activePath.value = cur.copy(points = newPoints)
                }
            }
            ToolType.LINE -> {
                dragStart?.let {
                    _activePath.value = Shape.LineSeg(it, offsetCanvas)
                }
            }
            ToolType.RECTANGLE -> {
                dragStart?.let {
                    _activePath.value = Shape.Rectangle(it, offsetCanvas)
                }
            }
            ToolType.CIRCLE -> {
                dragStart?.let { start ->
                    val radius = (offsetCanvas - start).getDistance()
                    _activePath.value = Shape.Circle(start, radius)
                }
            }
        }

    }

    fun endPath() {
        _activePath.value?.let { finished ->
            addShape(finished)
        }
        _activePath.value = null
        dragStart = null
    }

    fun onTransform(centroid: Offset, pan: Offset, zoom: Float, rotation: Float) {
        _interactionState.value = _interactionState.value.copy(
            pan = _interactionState.value.pan + pan,
            scale = (_interactionState.value.scale * zoom).coerceIn(0.2f, 5f)
        )
    }

    fun addShape(shape: Shape) {
        pushUndoState()
        val updated = _renderState.value.shapes + shape
        _renderState.value = _renderState.value.copy(shapes = updated)
    }

    fun drawGrid(drawScope: DrawScope, size: IntSize) {

        val stepPx = 80
        val color = Color.LightGray.copy(alpha = 0.5f)
        with(drawScope) {
            for (x in 0..size.width step stepPx) {
                drawLine(color = color, start = Offset(x.toFloat(), 0f), end = Offset(x.toFloat(), size.height.toFloat()), strokeWidth = 1f)
            }
            for (y in 0..size.height step stepPx) {
                drawLine(color = color, start = Offset(0f, y.toFloat()), end = Offset(size.width.toFloat(), y.toFloat()), strokeWidth = 1f)
            }
        }
    }

    fun drawShapes(drawScope: DrawScope, color: Color) {
        _renderState.value.shapes.forEach { it.draw(drawScope, color) }
    }

    fun drawActiveToolOverlay(drawScope: DrawScope, intSize: IntSize) {
        toolManager.drawOverlay(drawScope, intSize)
    }

    fun setDrawingTool(tool: ToolType) {
        _interactionState.value = _interactionState.value.copy(selectedTool = tool)
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.push(_renderState.value.shapes)
            val prev = undoStack.pop()
            _renderState.value = _renderState.value.copy(shapes = prev)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.push(_renderState.value.shapes)
            val next = redoStack.pop()
            _renderState.value = _renderState.value.copy(shapes = next)
        }
    }

    private fun pushUndoState() {
        undoStack.push(_renderState.value.shapes.toList())
        redoStack.clear()
    }

    fun exportCanvas() {
        val width = 1080
        val height = 1920
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)

        val paint = Paint().apply {
            color = android.graphics.Color.BLACK
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }

        _renderState.value.shapes.forEach { shape ->
            when (shape) {
                is Shape.LineSeg -> canvas.drawLine(
                    shape.a.x, shape.a.y, shape.b.x, shape.b.y, paint
                )
                is Shape.FreePath -> {
                    if (shape.points.size > 1) {
                        val path = Path().apply {
                            moveTo(shape.points[0].x, shape.points[0].y)
                            for (i in 1 until shape.points.size) {
                                lineTo(shape.points[i].x, shape.points[i].y)
                            }
                        }
                        canvas.drawPath(path, paint)
                    }
                }

                is Shape.Circle -> canvas.drawCircle(
                    shape.start.x, shape.start.y, shape.radius, paint
                )
                is Shape.Rectangle -> canvas.drawRect(
                    shape.start.x,
                    shape.start.y,
                    shape.end.x,
                    shape.end.y,
                    paint
                )
            }
        }

        val file = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "snappy_export_${System.currentTimeMillis()}.png"
        )
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        _downloadImage.value = true
    }
}
