package com.udaychugh.snappyrulerset.ui

import com.udaychugh.snappyrulerset.R
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udaychugh.snappyrulerset.model.ToolType
import com.udaychugh.snappyrulerset.vm.DrawingViewModel

@Composable
fun DrawingScreen(innerPadding: PaddingValues, vm: DrawingViewModel = viewModel()) {
    val interaction by vm.interactionState.collectAsState()
    val activePath by vm.activePath.collectAsState()
    val downloadStatus by vm.downloadImage.collectAsState()
    val renderState by vm.renderState.collectAsState()

    val context = LocalContext.current

    if (downloadStatus == true) {
        Toast.makeText(LocalContext.current, "Image saved to Gallery", Toast.LENGTH_SHORT).show()
    }

    val pathColor = if (isSystemInDarkTheme()) Color.White else Color.Black
    val toolBackGroundColor = if (isSystemInDarkTheme()) Color.DarkGray else Color.LightGray

    fun toCanvas(p: Offset): Offset {
        val pan = interaction.pan
        val scale = interaction.scale
        return Offset((p.x - pan.x) / scale, (p.y - pan.y) / scale)
    }

    Box(Modifier.fillMaxSize().padding(innerPadding)) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, rotation ->
                    vm.onTransform(centroid, pan, zoom, rotation)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        vm.startPath(toCanvas(offset))
                    },
                    onDrag = { change, _ ->
                        vm.extendPath(toCanvas(change.position))
                    },
                    onDragEnd = { vm.endPath() },
                    onDragCancel = { vm.endPath() }
                )
            }
        ) {
            withTransform({
                translate(interaction.pan.x, interaction.pan.y)
                scale(interaction.scale, interaction.scale)
            }) {
                vm.drawGrid(this, IntSize(size.width.toInt(), size.height.toInt()))
                vm.drawShapes(this, pathColor)
                renderState.shapes.forEach { it.draw(this@Canvas, pathColor) }

                activePath?.draw(this, pathColor)

                vm.drawActiveToolOverlay(this, IntSize(size.width.toInt(), size.height.toInt()))
            }
        }

        Column(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            IconButton(onClick = {
                vm.undo()
                Toast.makeText(context, "Undo", Toast.LENGTH_SHORT).show()
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_undo),
                    contentDescription = "Undo",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            IconButton(onClick = {
                vm.redo()
                Toast.makeText(context, "Redo", Toast.LENGTH_SHORT).show()
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_redo),
                    contentDescription = "Redo",
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            IconButton(onClick = { vm.exportCanvas() }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_download),
                    contentDescription = "Download",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(
                    color = toolBackGroundColor,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            IconButton(onClick = { vm.setDrawingTool(ToolType.FREEHAND) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_freehand),
                    contentDescription = "Free Hand Tool",
                    modifier = Modifier.size(18.dp),
                    tint = if (interaction.selectedTool == ToolType.FREEHAND) Color.Blue else pathColor
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { vm.setDrawingTool(ToolType.LINE) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_line),
                    contentDescription = "Ruler Tool",
                    modifier = Modifier.size(18.dp),
                    tint = if (interaction.selectedTool == ToolType.LINE) Color.Blue else pathColor
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { vm.setDrawingTool(ToolType.RECTANGLE) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rectangle),
                    contentDescription = "Rectangle Tool",
                    modifier = Modifier.size(18.dp),
                    tint = if (interaction.selectedTool == ToolType.RECTANGLE) Color.Blue else pathColor
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { vm.setDrawingTool(ToolType.CIRCLE) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_circle),
                    contentDescription = "Circle Tool",
                    modifier = Modifier.size(18.dp),
                    tint = if (interaction.selectedTool == ToolType.CIRCLE) Color.Blue else pathColor
                )
            }
        }
    }
}

