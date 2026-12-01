package com.subtrack.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.R
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.OnPrimaryAction
import com.subtrack.ui.theme.PrimaryAction

@Composable
fun LockScreen(
    onUnlock: () -> Unit,
    onDisable: (() -> Unit)? = null,
    unavailableHint: String? = null,
) {
    AmbientBackground {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PrimaryAction),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = OnPrimaryAction,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "订阅台账已锁定",
                    style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, letterSpacing = (-0.5).sp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    unavailableHint ?: "使用指纹或面容解锁",
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = InkSecondary),
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(PrimaryAction)
                        .clickable(onClick = onUnlock),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "解锁",
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OnPrimaryAction),
                    )
                }
                if (onDisable != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "关闭应用锁",
                        modifier = Modifier.clickable(onClick = onDisable).padding(10.dp),
                        style = TextStyle(fontSize = 14.sp, color = InkSecondary, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}
