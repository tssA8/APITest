package dev.app.benqapitest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Point
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.app.benqapitest.ui.theme.BenQAPITestTheme

private const val TAG = "MainActivityCompose"
private const val CVTE_FREEZE_BROADCAST_STRING = "com.cvte.android.intent.action.ONEKEY_FREEZE_SCREEN"

// BenQ/Lango 廣播
private const val ACTION_IS_SHOW_SIDE_BAR_ON = "action.benq.sidebar_on"
private const val ACTION_IS_SHOW_SIDE_BAR_OFF = "action.benq.sidebar_off"
private const val ACTION_IS_HID_CHANGE = "com.benq.action.HID_TOUCH_CHANGED"
private const val ACTION_AMS_LOGIN_STATUS_CHANGE = "com.benq.action.AMS_LOGIN_STATUS_CHANGED"
private const val ACTION_AMS_BACKLIGHT_CHANGED = "com.benq.action.BACKLIGHT_CHANGED"
private const val ACTION_AMS_TIME_OUT = "com.benq.action.AMS_TIMEOUT"
private const val ACTION_SOURCE_CHANGED = "com.benq.source.change"
private const val ACTION_APP_SWITCH_CHANGED = "com.benq.performLaunchActivity_action"
private const val ACTION_DET_PLUG_IN_CHANGED = "com.benq.broadcast.source.plugdet"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BenQAPITestTheme {
                MainScreen()
            }
        }
    }
}

@Composable
private fun MainScreen() {
    val context = LocalContext.current
    // 直接沿用既有 Java 版 BenQAction/IsidebarAction
    val commandAction = remember(context) { BenQAction(context) as IsidebarAction }

    var result by remember { mutableStateOf("—") }
    var broadcastMsg by remember { mutableStateOf("—") }
    var brightness by remember { mutableStateOf(50f) }

    // 初始化亮度
    LaunchedEffect(Unit) {
        val current = runCatching { commandAction.getBright() }.getOrDefault(50)
        brightness = current.coerceIn(0, 100).toFloat()
    }

    // 註冊廣播（Android 13+ 需要旗標）
    DisposableEffect(Unit) {
        val filter = IntentFilter().apply {
            addAction(ACTION_IS_SHOW_SIDE_BAR_ON)
            addAction(ACTION_IS_SHOW_SIDE_BAR_OFF)
            addAction(ACTION_IS_HID_CHANGE)
            addAction(ACTION_AMS_LOGIN_STATUS_CHANGE)
            addAction(ACTION_AMS_BACKLIGHT_CHANGED)
            addAction(ACTION_AMS_TIME_OUT)
            addAction(ACTION_SOURCE_CHANGED)
            addAction(ACTION_APP_SWITCH_CHANGED)
            addAction(ACTION_DET_PLUG_IN_CHANGED)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                val action = intent?.action ?: return
                Log.d(TAG, "onReceive: $action")
                broadcastMsg = action
            }
        }

        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        onDispose { context.unregisterReceiver(receiver) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Broadcast: $broadcastMsg", style = MaterialTheme.typography.bodyMedium)
        Text("Result: $result", style = MaterialTheme.typography.bodyMedium)
        Divider()

        // 亮度 Slider
        Text("Brightness: ${brightness.toInt()}")
        Slider(
            value = brightness,
            onValueChange = { v ->
                brightness = v
                runCatching { commandAction.setBright(v.toInt()) }
                    .onFailure {
                        Toast.makeText(
                            context,
                            "setBright error: ${it.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            },
            valueRange = 0f..100f,
            modifier = Modifier.fillMaxWidth()
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("isAndroid") {
                val isAndroid = runCatching { commandAction.isAndroidWindow() }.getOrDefault(true)
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                @Suppress("DEPRECATION")
                val point = Point().also { wm.defaultDisplay.getSize(it) }
                result = "isAndroid: $isAndroid, size: ${point.x}x${point.y}"
            }
            ActionBtn("SourceChannel") {
                val src = runCatching { commandAction.getSourceChannel() }.getOrDefault("ANDROID")
                result = "source channel: $src"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("InputSrcMap") {
                val map = runCatching { commandAction.getInputSrcPlugStateMap() }.getOrNull()
                result = buildString {
                    append("result:")
                    map?.forEach { (k, v) -> append(" $k=$v") } ?: append(" null")
                }
            }
            ActionBtn("isEyecareON") {
                val ok = runCatching { commandAction.isEyecareON() }.getOrDefault(false)
                result = "isEyeCareON: $ok"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("BootChannel") {
                runCatching { commandAction.changeToBootChannel() }
                result = "changeToBootChannel()"
            }
            ActionBtn("Set HDMI1") {
                runCatching { commandAction.setSourceChange(context, "HDMI1") }
                result = "setSourceChange: HDMI1"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("GetBright") {
                val b = runCatching { commandAction.getBright() }.getOrDefault(-1)
                brightness = b.coerceIn(0, 100).toFloat()
                result = "Bright: $b"
            }
            ActionBtn("Freeze(Bcast)") {
                context.sendBroadcast(Intent(CVTE_FREEZE_BROADCAST_STRING))
                result = "send freeze broadcast"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("Ams Login") { runCatching { commandAction.setAmsLogin() }; result = "AMS login" }
            ActionBtn("Ams Logout") { runCatching { commandAction.setAmsLogOut() }; result = "AMS logout" }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("Ams Get") {
                val v = runCatching { commandAction.getAms() }.getOrDefault(-1)
                result = "getAms: $v (LOGIN=1, LOGOUT=0)"
            }
            ActionBtn("Ams T=30s") {
                runCatching { commandAction.setAmsLogoutWithTimmer(30) }
                result = "setAmsLogout 30sec"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("Temp") {
                val t = runCatching { commandAction.getTemperature() }.getOrDefault(-1)
                result = "temperature: $t"
            }
            ActionBtn("Humidity") {
                val h = runCatching { commandAction.getHumidity() }.getOrDefault(-1)
                result = "humidity: $h"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("CO₂") {
                val c = runCatching { commandAction.getCo2() }.getOrDefault(-1)
                result = "co2: $c"
            }
            ActionBtn("PM2.5") {
                val p = runCatching { commandAction.getPMTwoPointFive() }.getOrDefault(-1)
                result = "PM2.5: $p"
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("PM10") {
                val p = runCatching { commandAction.getPM10() }.getOrDefault(-1)
                result = "PM10: $p"
            }
            ActionBtn("Tvoc") {
                val t = runCatching { commandAction.getTvoc() }.getOrDefault(null)?.toString() ?: "-1"
                result = "Tvoc: $t"
            }
        }

        Divider()

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBtn("WriteStrToTVOS") {
                runCatching { commandAction.WriteStrToTVOS(1, 0, 720, 300, 1440) }
                Toast.makeText(context, "WriteStrToTVOS 0,720,300,1440", Toast.LENGTH_SHORT).show()
            }
            ActionBtn("isShowSidebar") {
                val s = runCatching { commandAction.isShowSidebar() }.getOrDefault(true)
                Toast.makeText(context, "isShowSidebar: $s", Toast.LENGTH_SHORT).show()
            }
        }

        // 最後一顆改用 SingleActionBtn（Row 外使用）
        SingleActionBtn("Read Split Pkg") {
            val left = runCatching {
                Settings.System.getString(context.contentResolver, "split_screen_pkg_name_left")
            }.getOrNull()
            val right = runCatching {
                Settings.System.getString(context.contentResolver, "split_screen_pkg_name_right")
            }.getOrNull()
            result = "Left: $left, Right: $right"
        }
    }
}

/** 給 Row 內使用：佔等分寬度 */
@Composable
private fun RowScope.ActionBtn(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.weight(1f)) {
        Text(text)
    }
}

/** 給單顆使用：佔滿整列寬度 */
@Composable
fun SingleActionBtn(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text)
    }
}
