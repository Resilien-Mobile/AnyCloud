package com.baidaidai.anycloud.ui.component.things.purchaseScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer

// 基础 Banner：右侧装饰由调用方提供。
@Composable
fun Banner(
    title: String,
    description: String,
    badge: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    artwork: @Composable BoxScope.() -> Unit = {}
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height = 200.dp)
            .clip(shape = RoundedCornerShape(size = 28.dp))
            .background(color = containerColor)
    ) {
        Box(
            modifier = Modifier
                .align(alignment = Alignment.CenterEnd)
                .fillMaxWidth(fraction = 0.52f)
                .fillMaxHeight(),
            content = artwork
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(fraction = 0.58f)
                .fillMaxHeight()
                .padding(all = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = badge,
                modifier = Modifier
                    .clip(shape = RoundedCornerShape(size = 6.dp))
                    .background(color = contentColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                VerticalSpacer(height = 6.dp)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

}

