package com.tourisain.xiangu.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.xiangu.data.PerfumeImageResult
import com.tourisain.xiangu.data.PerfumeImageSearch
import kotlinx.coroutines.launch

@Composable
fun ImageSearchOverlay(
    initialQuery: String,
    backdrop: Backdrop,
    onDismiss: () -> Unit,
    onSelect: (PerfumeImageResult, String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var results by remember { mutableStateOf<List<PerfumeImageResult>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var searched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current

    fun runSearch() {
        val text = query.trim()
        if (text.isEmpty() || loading) return
        keyboard?.hide()
        loading = true
        error = null
        scope.launch {
            try {
                results = PerfumeImageSearch.search(text)
                searched = true
            } catch (_: Exception) {
                results = emptyList()
                error = "网络搜索失败，请稍后再试。"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (query.isNotBlank()) runSearch()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LimeWhite)
    ) {
        // Keep taps on empty space from reaching the editor underneath.
        Box(
            Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
        TopActions(
            backdrop = backdrop,
            onBack = onDismiss,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            BasicText(
                text = "搜索香水图片",
                style = T.pageTitle.copy(fontSize = 29.sp, lineHeight = 38.sp)
            )
            Spacer(Modifier.height(6.dp))
            BasicText(
                text = "仅显示严格匹配的香水图；选择后自动填入相关信息",
                style = T.micro.copy(color = Tertiary)
            )
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Paper)
                        .padding(horizontal = 17.dp, vertical = 13.dp)
                ) {
                    if (query.isEmpty()) {
                        BasicText(
                            text = "品牌或香水名",
                            style = T.input.copy(color = Tertiary.copy(alpha = 0.66f))
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        textStyle = T.input.copy(fontSize = 15.sp),
                        singleLine = true,
                        cursorBrush = SolidColor(Ink),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(10.dp))
                LiquidCircle(
                    backdrop = backdrop,
                    onClick = ::runSearch,
                    size = 46.dp,
                    enabled = !loading && query.isNotBlank(),
                    contentDescription = "搜索"
                ) {
                    GlyphIcon(
                        glyph = Glyph.SEARCH,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 1.5.dp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                loading -> SearchMessage("正在搜索……", Modifier.align(Alignment.Center))
                error != null -> SearchMessage(error!!, Modifier.align(Alignment.Center))
                searched && results.isEmpty() -> SearchMessage(
                    "没有找到可靠的香水图片。\n请使用完整品牌 + 香水名。",
                    Modifier.align(Alignment.Center)
                )
                results.isEmpty() -> SearchMessage(
                    "输入香水名称开始搜索",
                    Modifier.align(Alignment.Center)
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(results, key = { it.imageUrl }) { result ->
                        SearchResultCard(result = result, onClick = { onSelect(result, query.trim()) })
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: PerfumeImageResult,
    onClick: () -> Unit
) {
    val thumb = rememberRemoteImage(result.thumbUrl, 520)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(18.dp))
                .background(Paper),
            contentAlignment = Alignment.Center
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb,
                    contentDescription = result.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                BasicText(
                    text = "…",
                    style = T.meta.copy(color = Tertiary)
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        BasicText(
            text = result.title,
            style = T.meta.copy(fontSize = 10.5.sp, lineHeight = 15.sp, color = Secondary),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        BasicText(
            text = listOf(result.site, result.source)
                .filter { it.isNotBlank() }
                .joinToString("  ·  "),
            style = T.micro.copy(fontSize = 8.sp, letterSpacing = 0.5.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SearchMessage(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = T.body.copy(color = Secondary),
        modifier = modifier.padding(horizontal = 40.dp)
    )
}
