package com.example.attendify

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ReportNavy = Color(0xFF10294F)
private val ReportLight = Color(0xFFDDE1EC)

@Composable
fun ReportsScreen(onBackClick: () -> Unit = {}) {
    BackHandler { onBackClick() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            Text("←", fontSize = 26.sp, color = ReportNavy,
                modifier = Modifier.align(Alignment.CenterStart).clickable { onBackClick() })
            Text("Reports", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                color = ReportNavy, modifier = Modifier.align(Alignment.Center))
        }

        ReportCard("Attendance Rate") {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                        val ring = Stroke(width = 22.dp.toPx())
                        drawArc(ReportLight, 0f, 360f, false, style = ring)
                        drawArc(ReportNavy, -90f, 306f, false, style = ring)
                    }
                    Text("85%", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ReportNavy)
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Legend("Present", ReportNavy)
                    Legend("Absent", ReportLight)
                }
            }
        }

        ReportCard("Courses Summary") {
            CourseRow("Mobile Dev.", 88)
            CourseRow("Database Systems", 80)
            CourseRow("Algorithms", 87)
        }

        ReportCard("Weekly Trend") {
            TrendChart()
        }

        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ReportNavy)
        ) {
            Text("⤓  Export Report", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReportCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ReportNavy)
            content()
        }
    }
}

@Composable
private fun Legend(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(text, color = ReportNavy)
    }
}

@Composable
private fun CourseRow(name: String, percent: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontSize = 14.sp, color = ReportNavy, modifier = Modifier.weight(1.3f))
        Box(Modifier.weight(1f).height(8.dp).clip(CircleShape).background(ReportLight)) {
            Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight()
                .clip(CircleShape).background(ReportNavy))
        }
        Text("  $percent%", fontSize = 14.sp, color = ReportNavy)
    }
}

@Composable
private fun TrendChart() {
    val values = listOf(57, 77, 92, 98, 100)

    Canvas(Modifier.fillMaxWidth().height(120.dp).padding(vertical = 8.dp)) {
        val inset = 14.dp.toPx()
        val step = (size.width - 2 * inset) / 4
        val points = values.mapIndexed { i, v ->
            Offset(inset + step * i, size.height * (1 - v / 100f))
        }
        listOf(0f, 0.5f, 1f).forEach {
            drawLine(ReportLight, Offset(0f, size.height * it), Offset(size.width, size.height * it))
        }
        points.zipWithNext { a, b -> drawLine(ReportNavy, a, b, 3.dp.toPx()) }
        points.forEach { drawCircle(ReportNavy, 6.dp.toPx(), it) }
    }
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri").forEach {
            Text(it, fontSize = 12.sp, color = ReportNavy)
        }
    }
}