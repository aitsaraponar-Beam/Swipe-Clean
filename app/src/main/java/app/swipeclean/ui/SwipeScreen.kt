package app.swipeclean.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.swipeclean.AppViewModel
import app.swipeclean.MediaItem
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun SwipeScreen(vm: AppViewModel) {
    val item = vm.current
    OceanBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "กลับหน้าแรก", vm::goHome)
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                    Pill(vm.selectedYear?.toString() ?: "ทุกปี")
                    if (!(vm.monthStart == 1 && vm.monthEnd == 12)) {
                        Pill(
                            if (vm.monthStart == vm.monthEnd) ThaiMonths[vm.monthStart - 1]
                            else "${ThaiMonths[vm.monthStart - 1]}–${ThaiMonths[vm.monthEnd - 1]}",
                            Modifier.padding(start = 6.dp),
                        )
                    }
                }
                Box(Modifier.size(44.dp))
            }

            // Big One UI style counter
            Column(Modifier.padding(horizontal = 6.dp)) {
                Text("กำลังคัดรูป", fontSize = 14.sp, color = Ocean.Muted)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "%,d".format((vm.index + 1).coerceAtMost(vm.queue.size)),
                        fontSize = 52.sp, fontWeight = FontWeight.ExtraLight, color = Ocean.Navy, lineHeight = 56.sp,
                    )
                    Text(
                        " / %,d".format(vm.queue.size) + " รูป",
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ocean.Navy,
                        modifier = Modifier.padding(bottom = 8.dp, start = 6.dp),
                    )
                }
                val progress = if (vm.queue.isEmpty()) 0f else vm.index.toFloat() / vm.queue.size
                Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Ocean.Track)) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(Ocean.progressGradient))
                }
            }

            // Card stack
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.fillMaxSize().padding(start = 22.dp, end = 22.dp, top = 18.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFFD8ECF7)))
                Box(Modifier.fillMaxSize().padding(start = 10.dp, end = 10.dp, top = 9.dp, bottom = 6.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFFBFE2F3)))
                if (item != null) {
                    key(item.id) {
                        SwipeCard(item, onSwiped = vm::swipe)
                    }
                }
            }

            // Actions
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top,
            ) {
                ActionButton("ลบ", 72, Brush.linearGradient(listOf(Ocean.YellowSoft, Ocean.YellowSoft)), Ocean.YellowText, Icons.Filled.Delete, Ocean.YellowText) { vm.swipe(true) }
                ActionButton("ย้อน", 52, Brush.linearGradient(listOf(Color.White, Color.White)), Ocean.Muted, Icons.Filled.Refresh, Ocean.Navy, enabled = vm.canUndo) { vm.undo() }
                ActionButton("เก็บ", 72, Ocean.keepGradient, Ocean.Deep, Icons.Filled.Check, Color.White) { vm.swipe(false) }
            }

            BasketBar(vm.basket.size, vm.basket.sumOf { it.size }, onClick = vm::openReview)
        }
    }
}

@Composable
private fun SwipeCard(item: MediaItem, onSwiped: (Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current

    BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = 10.dp)) {
        val widthPx = with(density) { maxWidth.toPx() }
        val threshold = widthPx * 0.28f
        val dx = offsetX.value
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = dx
                    rotationZ = dx / widthPx * 14f
                }
                .shadow(16.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White)
                .pointerInput(item.id) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                val v = offsetX.value
                                if (abs(v) > threshold) {
                                    offsetX.animateTo(if (v > 0) widthPx * 1.5f else -widthPx * 1.5f, tween(180))
                                    onSwiped(v < 0) // left = delete, right = keep
                                } else {
                                    offsetX.animateTo(0f, tween(200))
                                }
                            }
                        },
                        onDragCancel = { scope.launch { offsetX.animateTo(0f, tween(200)) } },
                    ) { change, drag ->
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + drag.x) }
                    }
                },
        ) {
            AsyncImage(
                model = item.uri,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Stamp that fades in while dragging
            val strength = (abs(dx) / threshold).coerceIn(0f, 1f)
            if (dx < 0) Stamp("ลบ", Ocean.Yellow, Modifier.align(Alignment.TopStart).padding(16.dp).graphicsLayer { alpha = strength }.rotate(-8f))
            if (dx > 0) Stamp("เก็บ", Color.White, Modifier.align(Alignment.TopEnd).padding(16.dp).graphicsLayer { alpha = strength }.rotate(8f))

            if (item.isVideo) {
                Row(
                    Modifier.align(Alignment.TopEnd).padding(14.dp).clip(RoundedCornerShape(50)).background(Color(0x990B2350)).padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    val s = item.durationMs / 1000
                    Text(" วิดีโอ %d:%02d".format(s / 60, s % 60), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Info strip
            Row(
                Modifier.align(Alignment.BottomCenter).padding(14.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)).background(Color(0xD1FFFFFF)).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(thaiDate(item.dateMillis), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ocean.Navy)
                    Text("${item.bucketName} · ${item.name}", fontSize = 12.sp, color = Ocean.Muted, maxLines = 1)
                }
                Text(formatBytes(item.size), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ocean.SeaText)
            }
        }
    }
}

@Composable
private fun Stamp(text: String, color: Color, modifier: Modifier) {
    Text(
        text, color = color, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x590B2350))
            .border(3.dp, color, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun ActionButton(
    label: String, sizeDp: Int, bg: Brush, labelColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color,
    enabled: Boolean = true, onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(sizeDp.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(bg)
                .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
                .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size((sizeDp * 0.42f).dp))
        }
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = labelColor)
    }
}

@Composable
private fun BasketBar(count: Int, bytes: Long, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = count > 0,
        shape = RoundedCornerShape(24.dp),
        color = Ocean.Navy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(Ocean.Yellow), contentAlignment = Alignment.Center) {
                Text(count.toString(), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Ocean.Navy)
            }
            Text("  ตะกร้ารอลบ", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.weight(1f))
            Text("${formatBytes(bytes)} · ทบทวน ›", fontSize = 14.sp, fontWeight = FontWeight.Light, color = Color(0xFFBFE7F7))
        }
    }
}

fun thaiDate(millis: Long): String {
    // "14 ก.พ. 2019" (Gregorian year, Thai month names)
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val month = ThaiMonths[cal.get(java.util.Calendar.MONTH)]
    return "$day $month ${cal.get(java.util.Calendar.YEAR)}"
}
