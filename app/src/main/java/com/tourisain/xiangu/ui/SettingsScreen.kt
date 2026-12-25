package com.tourisain.xiangu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.xiangu.BuildConfig
import com.tourisain.xiangu.data.SortOrder

@Composable
fun SettingsScreen(
    sortOrder: SortOrder,
    fragranceCount: Int,
    backdrop: Backdrop,
    onBack: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onClearCollection: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TopActions(
            backdrop = backdrop,
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(bottom = 32.dp)
        ) {
            Spacer(Modifier.height(22.dp))

            BasicText(
                text = "排序方式",
                style = T.sectionCn,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))

            val orders = SortOrder.entries
            LiquidSegmented(
                backdrop = backdrop,
                options = orders.map { it.label },
                selectedIndex = orders.indexOf(sortOrder).coerceAtLeast(0),
                onSelect = { onSortChange(orders[it]) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(40.dp))
            Column(Modifier.padding(horizontal = 24.dp)) {
                BasicText(text = "关于", style = T.sectionCn)
                Spacer(Modifier.height(11.dp))
                BasicText(
                    text = "版本  v${BuildConfig.VERSION_NAME}",
                    style = T.meta
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "开发者  tourisain@163.com",
                    style = T.meta
                )

                Spacer(Modifier.height(24.dp))
                BasicText(
                    text = "所有香气只保存在这台设备上，不会上传，也不会共享。",
                    style = T.body.copy(fontSize = 11.5.sp, lineHeight = 21.sp),
                    modifier = Modifier.fillMaxWidth(0.92f)
                )

                if (fragranceCount > 0) {
                    Spacer(Modifier.height(30.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { confirmClear = true }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = "清空香气档案",
                            style = T.meta.copy(color = Oxblood.copy(alpha = 0.86f))
                        )
                    }
                }
            }
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "清空香气档案？",
            confirmLabel = "清空",
            destructive = true,
            onConfirm = {
                confirmClear = false
                onClearCollection()
            },
            onDismiss = { confirmClear = false }
        )
    }
}
