package app.swipeclean

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.swipeclean.ui.AppLogo
import app.swipeclean.ui.HomeScreen
import app.swipeclean.ui.Ocean
import app.swipeclean.ui.OceanBackground
import app.swipeclean.ui.ReviewScreen
import app.swipeclean.ui.SwipeCleanTheme
import app.swipeclean.ui.SwipeScreen

class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwipeCleanTheme { Root(vm) }
        }
    }
}

private fun mediaPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
    else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

@Composable
private fun Root(vm: AppViewModel) {
    val context = LocalContext.current
    fun hasAccess() = mediaPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
    var granted by remember { mutableStateOf(hasAccess()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted = hasAccess() }

    LaunchedEffect(granted) { if (granted) vm.load() }

    if (!granted) {
        PermissionScreen { permissionLauncher.launch(mediaPermissions()) }
    } else {
        Screens(vm)
    }
}

@Composable
private fun Screens(vm: AppViewModel) {
    val context = LocalContext.current

    // System "move to trash" confirmation dialog
    var pendingTrash by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    val trashLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val n = pendingTrash.size
            vm.onTrashed(pendingTrash)
            Toast.makeText(context, "ย้ายลงถังขยะแล้ว $n รายการ", Toast.LENGTH_SHORT).show()
        }
        pendingTrash = emptyList()
    }

    when (vm.screen) {
        Screen.Home -> HomeScreen(vm)
        Screen.Swipe -> {
            BackHandler { vm.goHome() }
            SwipeScreen(vm)
        }
        Screen.Review -> {
            BackHandler { vm.backToSwipeOrHome() }
            ReviewScreen(vm, onConfirmTrash = {
                val items = vm.basket.toList()
                if (items.isNotEmpty()) {
                    pendingTrash = items
                    val pi = MediaStore.createTrashRequest(context.contentResolver, items.map { it.uri }, true)
                    trashLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                }
            })
        }
    }
}

@Composable
private fun PermissionScreen(onAllow: () -> Unit) {
    OceanBackground {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(96.dp)
            Text("SwipeClean", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ocean.Navy)
            Text(
                "ปัดซ้ายเพื่อลบ ปัดขวาเพื่อเก็บ\nแอปต้องขออนุญาตเข้าถึงรูปและวิดีโอในเครื่อง\nข้อมูลไม่ถูกส่งออกไปไหน",
                textAlign = TextAlign.Center, color = Ocean.Muted, fontSize = 15.sp, lineHeight = 22.sp,
            )
            Button(
                onClick = onAllow,
                colors = ButtonDefaults.buttonColors(containerColor = Ocean.Deep),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text("อนุญาตให้เข้าถึงรูปทั้งหมด", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}
