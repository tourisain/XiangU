package com.tourisain.xiangu.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.xiangu.data.Fragrance
import com.tourisain.xiangu.data.SortOrder
import com.tourisain.xiangu.data.sortedBy

@Composable
fun HomeScreen(
    fragrances: List<Fragrance>,
    sortOrder: SortOrder,
    backdrop: Backdrop,
    onOpenFragrance: (Long) -> Unit,
    onAddFragrance: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ordered = fragrances.sortedBy(sortOrder)
    val listState = rememberLazyListState()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            BrandBar(
                backdrop = backdrop,
                onOpenSettings = onOpenSettings,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 142.dp)
            ) {
                item(key = "masthead") {
                    Column {
                        BasicText(text = "香气档案", style = T.hero)
                        Spacer(Modifier.height(9.dp))
                        BasicText(
                            text = if (ordered.isEmpty()) {
                                "尚未收藏"
                            } else {
                                "%02d   支香水".format(ordered.size)
                            },
                            style = T.count
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (ordered.isEmpty()) {
                    item(key = "empty") {
                        BasicText(
                            text = "从第一缕香气开始",
                            style = T.pageTitle.copy(fontSize = 28.sp, lineHeight = 38.sp)
                        )
                    }
                } else {
                    items(ordered, key = { it.id }) { fragrance ->
                        FragranceRow(
                            fragrance = fragrance,
                            onClick = { onOpenFragrance(fragrance.id) }
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            LiquidPill(
                backdrop = backdrop,
                onClick = onAddFragrance,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
                contentDescription = "记录香气"
            ) {
                GlyphIcon(
                    glyph = Glyph.PLUS,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 1.6.dp
                )
                Spacer(Modifier.width(11.dp))
                BasicText(text = "记录香气", style = T.button)
            }
        }
    }
}

@Composable
private fun FragranceRow(
    fragrance: Fragrance,
    onClick: () -> Unit
) {
    val thumbnail = rememberStoredImage(fragrance.imagePath, 160)
    Pressable(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(vertical = 17.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    BasicText(
                        text = fragrance.name,
                        style = T.perfume.copy(
                            fontFamily = serifFor(fragrance.name),
                            fontSize = 26.sp,
                            lineHeight = 32.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (fragrance.house.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        BasicText(
                            text = fragrance.house,
                            style = T.meta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (thumbnail != null) {
                    Spacer(Modifier.width(14.dp))
                    Image(
                        bitmap = thumbnail,
                        contentDescription = fragrance.name,
                        modifier = Modifier
                            .size(width = 54.dp, height = 68.dp)
                            .clip(RoundedCornerShape(11.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            if (fragrance.rating > 0 || fragrance.detailMeta.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (fragrance.rating > 0) {
                        StarRating(
                            value = fragrance.rating,
                            starSize = 12.dp,
                            spacing = 3.dp
                        )
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (fragrance.detailMeta.isNotBlank()) {
                        BasicText(text = fragrance.detailMeta, style = T.micro)
                    }
                }
            }
        }
    }
}
