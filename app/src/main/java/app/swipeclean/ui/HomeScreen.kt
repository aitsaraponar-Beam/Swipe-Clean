package app.swipeclean.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.swipeclean.AppViewModel

@Composable
fun HomeScreen(vm: AppViewModel) {
    OceanBackground {
        if (vm.loading && vm.all.isEmpty()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = Ocean.Sea)
        } else {
            HomeContent(vm)
        }
    }
}

@Composable
private fun HomeContent(vm: AppViewModel) {
    run {
        val filteredCount = vm.filtered.size
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLogo()
                    Text("SwipeClean", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ocean.Navy)
                }

                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraLight)) { append("วันนี้จะ") }
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("คัดรูปช่วงไหน?") }
                    },
                    fontSize = 30.sp, lineHeight = 38.sp, color = Ocean.Navy,
                    modifier = Modifier.padding(top = 8.dp),
                )

                StatsRow(vm)

                Section("ปี") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Chip("ทั้งหมด", vm.selectedYear == null) { vm.pickYear(null) } }
                        items(vm.years, key = { it.first }) { (year, _) ->
                            Chip(year.toString(), vm.selectedYear == year) { vm.pickYear(year) }
                        }
                    }
                }

                val monthLabel = if (vm.monthStart == 1 && vm.monthEnd == 12) "ทั้งปี"
                else if (vm.monthStart == vm.monthEnd) ThaiMonths[vm.monthStart - 1]
                else "${ThaiMonths[vm.monthStart - 1]} – ${ThaiMonths[vm.monthEnd - 1]}"
                Section("ช่วงเดือน", trailing = monthLabel, onTrailing = { vm.wholeYear() }) {
                    MonthGrid(vm.monthStart, vm.monthEnd, vm::tapMonth)
                }

                AlbumSection(vm)
            }

            StartButton(filteredCount, enabled = filteredCount > 0, onClick = vm::startSwiping)
        }
    }
}

@Composable
private fun StatsRow(vm: AppViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatBox(
            Modifier.weight(1f), formatBytes(vm.savedBytes), "ประหยัดไปแล้ว",
            bg = Ocean.keepGradient, fg = Color.White,
        )
        StatBox(
            Modifier.weight(1f), "%,d".format(vm.cleanedCount), "รูปที่ลบแล้ว",
            bg = Brush.linearGradient(listOf(Color.White, Color.White)), fg = Ocean.Navy,
        )
        StatBox(
            Modifier.weight(1f).clickable(enabled = vm.basket.isNotEmpty()) { vm.openReview() },
            vm.basket.size.toString(), "ค้างในตะกร้า",
            bg = Brush.linearGradient(listOf(Ocean.YellowSoft, Ocean.YellowSoft)), fg = Ocean.YellowText,
        )
    }
}

@Composable
private fun StatBox(modifier: Modifier, value: String, label: String, bg: Brush, fg: Color) {
    Column(
        modifier
            .shadow(2.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1)
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Light, color = fg)
    }
}

@Composable
private fun Section(
    title: String,
    trailing: String? = null,
    onTrailing: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ocean.Muted)
            if (trailing != null) {
                Text(
                    trailing, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ocean.SeaText,
                    modifier = if (onTrailing != null) Modifier.clickable(onClick = onTrailing) else Modifier,
                )
            }
        }
        content()
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .height(40.dp)
            .clip(shape)
            .then(if (selected) Modifier.background(Ocean.Navy) else Modifier.background(Color.White).border(1.dp, Ocean.Line, shape))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selected) Color.White else Ocean.Navy,
        )
    }
}

@Composable
private fun MonthGrid(start: Int, end: Int, onTap: (Int) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (row in 0 until 2) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 6) {
                    val m = row * 6 + col + 1
                    val inRange = m in start..end
                    // Range is drawn as one continuous band per row.
                    val leftEdge = m == start || col == 0
                    val rightEdge = m == end || col == 5
                    val shape = RoundedCornerShape(
                        topStart = if (leftEdge) 18.dp else 0.dp, bottomStart = if (leftEdge) 18.dp else 0.dp,
                        topEnd = if (rightEdge) 18.dp else 0.dp, bottomEnd = if (rightEdge) 18.dp else 0.dp,
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(if (inRange) shape else RoundedCornerShape(18.dp))
                            .then(if (inRange) Modifier.background(Ocean.progressGradient) else Modifier)
                            .clickable { onTap(m) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            ThaiMonths[m - 1], fontSize = 13.sp,
                            fontWeight = if (inRange) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (inRange) Color.White else Ocean.Navy,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumSection(vm: AppViewModel) {
    var showAll by remember { mutableStateOf(false) }
    val albums = vm.albums
    val shown = if (showAll) albums else albums.take(5)
    Section(
        "อัลบั้ม",
        trailing = if (vm.selectedAlbums.isEmpty()) "ทุกอัลบั้ม" else "ล้างที่เลือก",
        onTrailing = { vm.clearAlbums() },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            if (albums.isEmpty()) {
                Text("ไม่มีรูปในช่วงนี้", color = Ocean.Muted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 14.dp))
            }
            shown.forEach { album ->
                val checked = album.id in vm.selectedAlbums
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable(role = Role.Checkbox) { vm.toggleAlbum(album.id) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(Ocean.progressGradient))
                    Text(
                        album.name, fontSize = 15.sp, color = Ocean.Navy, modifier = Modifier.weight(1f),
                        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1,
                    )
                    Text("%,d".format(album.count), fontSize = 13.sp, color = Ocean.Muted)
                    Checkbox(
                        checked = checked, onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = Ocean.Deep),
                    )
                }
            }
            if (albums.size > 5) {
                Text(
                    if (showAll) "ย่อรายการ" else "ดูทั้งหมด ${albums.size} อัลบั้ม",
                    color = Ocean.SeaText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().clickable { showAll = !showAll }.padding(vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun StartButton(count: Int, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp))) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .shadow(if (enabled) 10.dp else 0.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(if (enabled) Ocean.keepGradient else Brush.linearGradient(listOf(Ocean.Line, Ocean.Line)))
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("เริ่มปัด", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.size(8.dp))
            Text("· %,d รูป".format(count), fontSize = 15.sp, fontWeight = FontWeight.Light, color = Color.White)
        }
    }
}
