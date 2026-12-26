
package com.antiads.ai

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

private val Background = Color(0xFF080D18)
private val Panel = Color(0xFF111C2E)
private val Blue = Color(0xFF16B9FF)
private val Green = Color(0xFF20D995)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AntiAdsScreen()
        }
    }
}

@Composable
fun AntiAdsScreen() {

    val context = LocalContext.current

    var protection by remember {
        mutableStateOf(false)
    }

    var blockedCount by remember {
        mutableLongStateOf(AdBlockStats.getBlockedCount())
    }

    LaunchedEffect(Unit) {
        while (true) {
            blockedCount = AdBlockStats.getBlockedCount()
            delay(1000)
        }
    }

    val vpnPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == android.app.Activity.RESULT_OK) {

                val intent = Intent(
                    context,
                    AdBlockVpnService::class.java
                ).apply {
                    action = AdBlockVpnService.ACTION_START
                }

                ContextCompat.startForegroundService(context, intent)
                protection = true

            } else {
                protection = false
            }
        }

    fun activateProtection() {

        val permissionIntent = VpnService.prepare(context)

        if (permissionIntent != null) {
            vpnPermissionLauncher.launch(permissionIntent)
        } else {

            val intent = Intent(
                context,
                AdBlockVpnService::class.java
            ).apply {
                action = AdBlockVpnService.ACTION_START
            }

            ContextCompat.startForegroundService(context, intent)
            protection = true
        }
    }

    fun deactivateProtection() {

        val intent = Intent(
            context,
            AdBlockVpnService::class.java
        ).apply {
            action = AdBlockVpnService.ACTION_STOP
        }

        context.startService(intent)
        protection = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ANTI ADS AI",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Creado por Leonardo Suárez",
                color = Color.LightGray,
                fontSize = 10.sp
            )

            Text(
                text = "PROTECCIÓN INTELIGENTE",
                color = Blue,
                fontSize = 12.sp,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(15.dp))

            Box(
                modifier = Modifier
                    .size(175.dp)
                    .background(
                        color = Panel,
                        shape = RoundedCornerShape(100.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🛡️",
                    fontSize = 85.sp
                )
            }

            Text(
                text = if (protection)
                    "PROTECCIÓN ACTIVADA"
                else
                    "PROTECCIÓN DESACTIVADA",
                color = if (protection) Green else Color.LightGray,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    if (protection) {
                        deactivateProtection()
                    } else {
                        activateProtection()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (protection)
                        Color(0xFF26364B)
                    else
                        Blue
                ),
                shape = RoundedCornerShape(16.dp)
            ) {

                Text(
                    text = if (protection)
                        "DESACTIVAR"
                    else
                        "ACTIVAR PROTECCIÓN",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(18.dp)
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "ESTADÍSTICAS",
                        color = Blue,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = blockedCount.toString(),
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Consultas publicitarias bloqueadas",
                        color = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "ANTIADS AI • VERSIÓN 1.0",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}
