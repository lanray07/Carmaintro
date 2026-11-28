package com.carmaintro.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Small original line icons; avoid shipping a complete extended icon catalog. */
object AppIcons {
    val Premium=icon("Premium") {moveTo(3f,8f);lineTo(7f,3f);lineTo(17f,3f);lineTo(21f,8f);lineTo(12f,22f);close();moveTo(3f,8f);lineTo(21f,8f);moveTo(7f,3f);lineTo(9f,8f);lineTo(12f,22f);lineTo(15f,8f);lineTo(17f,3f)}
    private fun icon(name:String,draw:PathBuilder.()->Unit)=ImageVector.Builder(name,24.dp,24.dp,24f,24f).apply {
        path(fill=null,stroke=SolidColor(Color.Black),strokeLineWidth=1.7f,strokeLineCap=StrokeCap.Round,strokeLineJoin=StrokeJoin.Round,pathBuilder=draw)
    }.build()
    val Car=icon("Vehicle") {moveTo(3f,10f);lineTo(6f,5f);lineTo(17f,5f);lineTo(21f,10f);lineTo(21f,19f);lineTo(18f,19f);lineTo(18f,16f);lineTo(6f,16f);lineTo(6f,19f);lineTo(3f,19f);close();moveTo(3f,10f);lineTo(21f,10f);moveTo(6f,13f);lineTo(8f,13f);moveTo(16f,13f);lineTo(18f,13f)}
    val Dashboard=icon("Dashboard") {moveTo(3f,3f);lineTo(10f,3f);lineTo(10f,10f);lineTo(3f,10f);close();moveTo(14f,3f);lineTo(21f,3f);lineTo(21f,10f);lineTo(14f,10f);close();moveTo(3f,14f);lineTo(10f,14f);lineTo(10f,21f);lineTo(3f,21f);close();moveTo(14f,14f);lineTo(21f,14f);lineTo(21f,21f);lineTo(14f,21f);close()}
    val Cost=icon("Costs") {moveTo(3f,5f);lineTo(21f,5f);lineTo(21f,20f);lineTo(3f,20f);close();moveTo(3f,9f);lineTo(21f,9f);moveTo(7f,16f);lineTo(7f,13f);moveTo(12f,16f);lineTo(12f,12f);moveTo(17f,16f);lineTo(17f,14f)}
    val Document=icon("Record") {moveTo(5f,2f);lineTo(15f,2f);lineTo(20f,7f);lineTo(20f,22f);lineTo(5f,22f);close();moveTo(15f,2f);lineTo(15f,7f);lineTo(20f,7f);moveTo(9f,11f);lineTo(16f,11f);moveTo(9f,15f);lineTo(16f,15f);moveTo(9f,19f);lineTo(14f,19f)}
    val Speed=icon("Odometer") {moveTo(3f,18f);curveTo(0f,1f,24f,1f,21f,18f);lineTo(3f,18f);moveTo(12f,15f);lineTo(17f,8f);moveTo(6f,12f);lineTo(7f,12f)}
    val Mic=icon("Voice") {moveTo(9f,5f);curveTo(9f,1f,15f,1f,15f,5f);lineTo(15f,11f);curveTo(15f,15f,9f,15f,9f,11f);close();moveTo(6f,10f);curveTo(6f,20f,18f,20f,18f,10f);moveTo(12f,18f);lineTo(12f,22f);moveTo(8f,22f);lineTo(16f,22f)}
    val Attach=icon("Attachment") {moveTo(8f,13f);lineTo(15f,6f);curveTo(20f,1f,25f,7f,20f,12f);lineTo(11f,21f);curveTo(5f,27f,-2f,18f,4f,12f);lineTo(12f,4f)}
    val Sound=icon("Spoken feedback") {moveTo(3f,9f);lineTo(7f,9f);lineTo(12f,4f);lineTo(12f,20f);lineTo(7f,15f);lineTo(3f,15f);close();moveTo(16f,8f);curveTo(19f,10f,19f,14f,16f,16f);moveTo(19f,5f);curveTo(24f,9f,24f,15f,19f,19f)}
}
