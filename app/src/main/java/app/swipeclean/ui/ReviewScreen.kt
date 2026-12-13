package app.swipeclean.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.swipeclean.AppViewModel
import coil.compose.AsyncImage

@Composable
fun ReviewScreen(vm: AppViewModel, onConfirmTrash: () -> Unit) {
    val items = vm.basket.toList()
    val bytes = items.sumOf { it.size }
    OceanBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "กลับไปปัดต่อ", vm::backToSwipeOrHome)
                }
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraLight)) { append("ตะกร้า") }
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("รอลบ") }
                    },
                    fontSize = 34.sp, color = Ocean.Navy,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("${items.size} รายการ")
                    Pill(formatBytes(bytes))
                }
                Text("แตะรูปเพื่อเอาออกจากตะกร้า (จะถือว่าเก็บไว้)", fontSize = 13.sp, color = Ocean.Muted)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Ocean.SkySoft)
                            .clickable(role = Role.Button, onClickLabel = "เอาออกจากตะกร้า") { vm.removeFromBasket(item) },
                    ) {
                        AsyncImage(item.uri, item.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).clip(CircleShape).background(Color(0xCC0B2350)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        if (item.isVideo) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(18.dp))
                        }
                    }
                }
            }

            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "รูปจะไปอยู่ในถังขยะของเครื่อง กู้คืนได้ภายใน 30 วัน",
                    fontSize = 12.sp, color = Ocean.Muted, modifier = Modifier.padding(bottom = 10.dp),
                )
                val enabled = items.isNotEmpty()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(if (enabled) 8.dp else 0.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.linearGradient(listOf(Ocean.Yellow, Color(0xFFFFB800))))
                        .clickable(enabled = enabled, role = Role.Button, onClick = onConfirmTrash),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Delete, null, tint = Color(0xFF2A1D00))
                    Text(
                        "  ย้ายลงถังขยะ ${items.size} รายการ",
                        fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2A1D00),
                    )
                }
            }
        }
    }
}
