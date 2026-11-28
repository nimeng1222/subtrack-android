package com.subtrack.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtrack.ui.components.AmbientBackground
import com.subtrack.ui.components.GlassCard
import com.subtrack.ui.components.nativeShadow
import com.subtrack.ui.theme.Accent
import com.subtrack.ui.theme.Ink
import com.subtrack.ui.theme.InkSecondary
import com.subtrack.ui.theme.SubTrackTheme

/**
 * 锁屏遮罩。不使用独立 Activity：那样会在最近任务里留下一个"锁"的截图，
 * 反而泄露"这里有东西被锁着"。用全屏 Composable 覆盖即可。
 */
@Composable
fun LockScreen(
    onUnlock: () -> Unit,
    onDisable: (() -> Unit)? = null,
    unavailableHint: String? = null,
) {
    AmbientBackground {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 锁形图标：两个圆角矩形拼，不引图标资源
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(26.dp, 20.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Accent),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "订阅台账已锁定",
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    unavailableHint ?: "用指纹或面容解锁",
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, color = InkSecondary),
                )
                Spacer(Modifier.height(22.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .nativeShadow(14.dp, blur = 16.dp, dy = 7.dp, color = 0x3D0A7CFF)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Accent)
                        .clickable(onClick = onUnlock),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "解锁",
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White),
                    )
                }
                if (onDisable != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "关闭应用锁",
                        modifier = Modifier.clickable(onClick = onDisable).padding(8.dp),
                        style = TextStyle(fontSize = 13.sp, color = InkSecondary),
                    )
                }
            }
        }
    }
}
