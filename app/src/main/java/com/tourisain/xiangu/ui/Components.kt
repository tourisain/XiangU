package com.tourisain.xiangu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kyant.backdrop.Backdrop

@Composable
fun BrandBar(
    backdrop: Backdrop,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = "XiangU",
            style = T.wordmark,
            modifier = Modifier.width(170.dp)
        )
        Spacer(Modifier.weight(1f))
        LiquidCircle(
            backdrop = backdrop,
            onClick = onOpenSettings,
            contentDescription = "设置"
        ) {
            GlyphIcon(Glyph.SETTINGS)
        }
    }
}

@Composable
fun TopActions(
    backdrop: Backdrop,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidCircle(
            backdrop = backdrop,
            onClick = onBack,
            contentDescription = "返回"
        ) {
            GlyphIcon(Glyph.BACK)
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun LuxeField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: Dp = 0.dp,
    textStyle: TextStyle = T.input,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Box(
        modifier = modifier.then(
            if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier
        )
    ) {
        if (value.isEmpty()) {
            BasicText(
                text = placeholder,
                style = textStyle.copy(color = Tertiary.copy(alpha = 0.68f)),
                maxLines = if (singleLine) 1 else 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = textStyle.copy(fontFamily = serifFor(value.ifBlank { placeholder })),
            cursorBrush = SolidColor(Ink),
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier)
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .fillMaxWidth()
                .shadow(26.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Paper)
                .padding(horizontal = 26.dp, vertical = 26.dp)
        ) {
            BasicText(
                text = title,
                style = T.pageTitle.copy(fontSize = 27.sp, lineHeight = 34.sp)
            )
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    BasicText(
                        text = "取消",
                        style = T.meta.copy(color = Secondary)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (destructive) Oxblood else Ink)
                        .clickable(onClick = onConfirm)
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = T.meta.copy(
                            color = LimeWhiteLight,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
            }
        }
    }
}
