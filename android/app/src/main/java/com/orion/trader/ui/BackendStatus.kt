package com.orion.trader.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ConnectionState { Idle, Loading, Connected, Error }

@Composable fun BackendStatusCard(state: ConnectionState, error: String? = null, onRetry: () -> Unit = {}) {
    Surface(color = Color(0xFF141414), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            when (state) {
                ConnectionState.Loading -> CircularProgressIndicator(color = Color.LightGray, strokeWidth = 2.dp)
                ConnectionState.Connected -> Text("●", color = Color(0xFFE6E6E6))
                else -> Text("○", color = Color(0xFF999999))
            }
            Column(Modifier.weight(1f)) {
                Text(when(state) { ConnectionState.Idle -> "Backend not connected"; ConnectionState.Loading -> "Checking Orion service…"; ConnectionState.Connected -> "Orion service connected"; ConnectionState.Error -> "Orion service unavailable" }, color=Color.White, fontSize=12.sp)
                if (state == ConnectionState.Error) Text(error ?: "Check your connection and try again.", color=Color(0xFFAAAAAA), fontSize=10.sp, modifier=Modifier.padding(top=4.dp))
                if (state == ConnectionState.Idle) Text("No live market data loaded", color=Color(0xFF999999), fontSize=10.sp, modifier=Modifier.padding(top=4.dp))
            }
            if (state == ConnectionState.Error || state == ConnectionState.Idle) Button(onClick=onRetry, colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF333333),contentColor=Color.White)) { Text("Retry",fontSize=10.sp) }
        }
    }
}
