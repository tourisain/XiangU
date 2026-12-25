package com.tourisain.xiangu.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.xiangu.data.Fragrance
import com.tourisain.xiangu.util.formatArchiveDate

@Composable
fun DetailScreen(
    fragrance: Fragrance,
    backdrop: Backdrop,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val scroll = rememberScrollState()
    val hero = rememberStoredImage(fragrance.imagePath, 1200)
    val titleSize = when {
        fragrance.name.length > 24 -> 33.sp
        fragrance.name.length > 16 -> 38.sp
        else -> 44.sp
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        TopActions(
            backdrop = backdrop,
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            trailing = {
                LiquidCircle(
                    backdrop = backdrop,
                    onClick = onEdit,
                    contentDescription = "编辑"
                ) {
                    GlyphIcon(Glyph.EDIT)
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 64.dp)
        ) {
            Spacer(Modifier.height(18.dp))

            if (hero != null) {
                Image(
                    bitmap = hero,
                    contentDescription = fragrance.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                        .clip(RoundedCornerShape(26.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(26.dp))
            }

            if (fragrance.house.isNotBlank()) {
                BasicText(
                    text = fragrance.house.uppercase(),
                    style = T.meta.copy(letterSpacing = 1.3.sp)
                )
                Spacer(Modifier.height(11.dp))
            }

            BasicText(
                text = fragrance.name,
                style = T.detailTitle.copy(
                    fontFamily = serifFor(fragrance.name),
                    fontSize = titleSize,
                    lineHeight = titleSize * 1.12f
                ),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            if (fragrance.detailMeta.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                BasicText(text = fragrance.detailMeta, style = T.micro)
            }

            if (fragrance.rating > 0) {
                Spacer(Modifier.height(18.dp))
                StarRating(
                    value = fragrance.rating,
                    starSize = 15.dp,
                    spacing = 5.dp
                )
            }

            if (fragrance.description.isNotBlank()) {
                Spacer(Modifier.height(26.dp))
                BasicText(
                    text = fragrance.description,
                    style = T.body.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 25.sp,
                        color = Secondary
                    )
                )
            }

            if (fragrance.notes.isNotBlank()) {
                Spacer(Modifier.height(44.dp))
                BasicText(text = "香调笔记", style = T.sectionCn)
                Spacer(Modifier.height(12.dp))
                BasicText(
                    text = fragrance.notes,
                    style = T.note.copy(fontFamily = serifFor(fragrance.notes))
                )
            }

            if (fragrance.review.isNotBlank()) {
                Spacer(Modifier.height(30.dp))
                BasicText(text = "私人笔记", style = T.sectionCn)
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = fragrance.review,
                    style = T.body.copy(
                        fontSize = 14.sp,
                        lineHeight = 27.sp,
                        color = Secondary
                    )
                )
            }

            Spacer(Modifier.height(42.dp))
            BasicText(
                text = "收录于 ${formatArchiveDate(fragrance.createdAt)}",
                style = T.micro
            )
        }
    }
}
