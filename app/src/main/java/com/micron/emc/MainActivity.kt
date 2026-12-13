package com.micron.emc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.micron.emc.ui.dashboard.DashboardViewModel
import com.micron.emc.ui.project.ProjectListScreen
import com.micron.emc.ui.theme.BgDarkBlue
import com.micron.emc.ui.theme.BorderBlue
import com.micron.emc.ui.theme.CardBg
import com.micron.emc.ui.theme.CyanNeon
import com.micron.emc.ui.theme.EMCControlTheme
import com.micron.emc.ui.theme.GreenSafe
import com.micron.emc.ui.theme.OrangeWarning
import com.micron.emc.ui.theme.PurpleRam
import com.micron.emc.ui.theme.RedDanger
import com.micron.emc.ui.theme.TextGray

private const val DASHBOARD_ROUTE = "dashboard"
private const val PROJECTS_ROUTE = "projects"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            EMCControlTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    EMCAppNavigation()
                }
            }
        }
    }
}

@Composable
fun EMCAppNavigation() {
    val navController = rememberNavController()
    val dashboardViewModel: DashboardViewModel = viewModel()

    NavHost(navController = navController, startDestination = DASHBOARD_ROUTE) {
        composable(DASHBOARD_ROUTE) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToProjects = { navController.navigate(PROJECTS_ROUTE) }
            )
        }
        composable(PROJECTS_ROUTE) {
            ProjectListScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun DashboardScreen(viewModel: DashboardViewModel, onNavigateToProjects: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(BgDarkBlue, Color.Black)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("EMC Control", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Smart Monitor • ตัวอย่าง", color = CyanNeon, fontSize = 12.sp)
                }
            }
            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextGray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, BorderBlue, RoundedCornerShape(16.dp))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = if (uiState.isMonitoring) CyanNeon else TextGray, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(if (uiState.isMonitoring) GreenSafe else RedDanger))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (uiState.isMonitoring) "กำลังเฝ้าดู (ตัวอย่าง)" else "หยุดการเฝ้าดูแล้ว",
                            color = if (uiState.isMonitoring) GreenSafe else RedDanger,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text("ข้อมูลจำลอง • ตรวจล่าสุด: ${uiState.lastChecked}", color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = viewModel::toggleMonitoring,
                        border = BorderStroke(1.dp, if (uiState.isMonitoring) RedDanger else GreenSafe),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(if (uiState.isMonitoring) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null, tint = if (uiState.isMonitoring) RedDanger else GreenSafe, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (uiState.isMonitoring) "หยุดเฝ้าดู" else "เริ่มเฝ้าดู", color = if (uiState.isMonitoring) RedDanger else GreenSafe, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(Modifier.weight(1f), "RAM ว่าง", "${(uiState.ramUsage * 100).toInt()}%", Icons.Default.Memory, PurpleRam, uiState.ramUsage)
            InfoCard(Modifier.weight(1f), "พื้นที่จัดเก็บ", "${(uiState.storageUsage * 100).toInt()}%", Icons.Default.Storage, OrangeWarning, uiState.storageUsage, true)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(Modifier.weight(1f), "แบตเตอรี่", "${uiState.batteryLevel}%", Icons.Default.BatteryFull, GreenSafe, uiState.batteryLevel / 100f)
            InfoCard(Modifier.weight(1f), "เครือข่าย", uiState.networkStatus, Icons.Default.Wifi, CyanNeon, 1f)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("เมนูควบคุมด่วน", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ActionButton(Icons.Default.Folder, "โครงการ", CyanNeon, onNavigateToProjects)
            ActionButton(Icons.Default.Notifications, "ทดสอบแจ้งเตือน", GreenSafe)
            ActionButton(Icons.Default.Security, "ความปลอดภัย", PurpleRam)
            ActionButton(Icons.Default.Settings, "ตั้งค่า", OrangeWarning)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, title: String, value: String, icon: ImageVector, color: Color, progress: Float, isWarning: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, BorderBlue, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, color = TextGray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = if (isWarning) OrangeWarning else color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = progress.coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)), color = color, trackColor = Color.DarkGray)
        }
    }
}

@Composable
fun ActionButton(icon: ImageVector, label: String, color: Color, onClick: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.clickable(enabled = onClick != null, role = Role.Button, onClick = { onClick?.invoke() }),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.2f)).border(1.dp, color, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = TextGray, fontSize = 10.sp)
    }
}
