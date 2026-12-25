package com.tourisain.xiangu.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.xiangu.data.Fragrance
import com.tourisain.xiangu.data.FragranceImageStore
import com.tourisain.xiangu.data.OptimizedImage
import com.tourisain.xiangu.data.PerfumeDetails
import com.tourisain.xiangu.data.PerfumeImageResult
import com.tourisain.xiangu.data.PerfumeInfoFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EditorScreen(
    initial: Fragrance?,
    backdrop: Backdrop,
    onToneChange: (Color?) -> Unit,
    onBack: () -> Unit,
    onSave: (Fragrance) -> Unit,
    onDelete: ((Long) -> Unit)?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    val isEditing = initial != null
    val stateKey = initial?.id ?: -1L

    var name by rememberSaveable(stateKey) { mutableStateOf(initial?.name.orEmpty()) }
    var house by rememberSaveable(stateKey) { mutableStateOf(initial?.house.orEmpty()) }
    var family by rememberSaveable(stateKey) { mutableStateOf(initial?.family.orEmpty()) }
    var concentration by rememberSaveable(stateKey) { mutableStateOf(initial?.concentration.orEmpty()) }
    var sizeText by rememberSaveable(stateKey) {
        mutableStateOf(initial?.sizeMl?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var year by rememberSaveable(stateKey) { mutableIntStateOf(initial?.year ?: 0) }
    var notes by rememberSaveable(stateKey) { mutableStateOf(initial?.notes.orEmpty()) }
    var description by rememberSaveable(stateKey) { mutableStateOf(initial?.description.orEmpty()) }
    var review by rememberSaveable(stateKey) { mutableStateOf(initial?.review.orEmpty()) }
    var rating by rememberSaveable(stateKey) { mutableIntStateOf(initial?.rating ?: 0) }
    var imagePath by rememberSaveable(stateKey) { mutableStateOf(initial?.imagePath.orEmpty()) }
    var imageTone by rememberSaveable(stateKey) { mutableIntStateOf(initial?.imageTone ?: 0) }
    var pendingImage by remember { mutableStateOf<OptimizedImage?>(null) }
    var processing by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<String?>(null) }
    var autoFillNote by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val latestPending by rememberUpdatedState(pendingImage)
    DisposableEffect(Unit) {
        onDispose {
            latestPending?.let { FragranceImageStore.delete(it.path) }
        }
    }

    val shownPath = pendingImage?.path ?: imagePath
    val preview = rememberStoredImage(shownPath, 900)
    val canSave = name.isNotBlank()

    fun acceptImage(optimized: OptimizedImage?) {
        if (optimized == null) {
            imageError = "无法读取这张图片，请换一张。"
            return
        }
        imageError = null
        val previous = pendingImage
        pendingImage = optimized
        imageTone = optimized.tone
        onToneChange(Color(optimized.tone))
        previous?.let { FragranceImageStore.delete(it.path) }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun closeSearch() {
        showSearch = false
        onToneChange(
            if (imageTone != 0 && shownPath.isNotBlank()) Color(imageTone) else null
        )
    }

    BackHandler(enabled = showSearch) { closeSearch() }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        processing = true
        scope.launch {
            val optimized = withContext(Dispatchers.IO) {
                FragranceImageStore.optimize(context, uri)
            }
            processing = false
            acceptImage(optimized)
        }
    }

    fun openPicker() {
        focusManager.clearFocus()
        imageError = null
        picker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun openSearch() {
        focusManager.clearFocus()
        imageError = null
        onToneChange(null)
        showSearch = true
    }

    fun useSearchResult(result: PerfumeImageResult, searchedName: String) {
        closeSearch()
        processing = true
        imageError = null
        autoFillNote = null
        scope.launch {
            val imageTask = async(Dispatchers.IO) {
                runCatching {
                    FragranceImageStore.optimizeRemote(
                        context,
                        listOf(result.imageUrl, result.thumbUrl)
                    )
                }.getOrNull()
            }
            val infoTask = async(Dispatchers.IO) {
                runCatching {
                    PerfumeInfoFetcher.fetch(
                        pageUrl = result.pageUrl,
                        fallbackTitle = result.title,
                        fallbackQuery = searchedName,
                        fallbackDescription = result.description
                    )
                }.getOrNull() ?: PerfumeDetails(name = searchedName)
            }

            try {
                val optimized = imageTask.await()
                val details = infoTask.await()

                if (optimized == null) {
                    imageError = "图片下载失败，请换一张。"
                } else {
                    acceptImage(optimized)
                }

                val filled = mutableListOf<String>()
                if (name.isBlank()) {
                    val value = details.name.ifBlank { searchedName }
                    if (value.isNotBlank()) {
                        name = value
                        filled += "名称"
                    }
                }
                if (house.isBlank() && details.brand.isNotBlank()) {
                    house = details.brand
                    filled += "品牌"
                }
                if (family.isBlank() && details.family.isNotBlank()) {
                    family = details.family
                    filled += "香调家族"
                }
                if (concentration.isBlank() && details.concentration.isNotBlank()) {
                    concentration = details.concentration
                    filled += "浓度"
                }
                if (sizeText.isBlank() && details.sizeMl > 0) {
                    sizeText = details.sizeMl.toString()
                    filled += "容量"
                }
                if (year == 0 && details.year > 0) {
                    year = details.year
                    filled += "年份"
                }
                if (notes.isBlank() && details.notes.isNotBlank()) {
                    notes = details.notes
                    filled += "香调"
                }
                if (description.isBlank() && details.description.isNotBlank()) {
                    description = details.description
                    filled += "简介"
                }
                autoFillNote = if (filled.isEmpty()) {
                    "未获取到更多信息，可手动补充。"
                } else {
                    "已自动填入：" + filled.joinToString("、")
                }
            } finally {
                processing = false
            }
        }
    }

    fun save() {
        if (!canSave) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        focusManager.clearFocus()
        val now = System.currentTimeMillis()
        val id = initial?.id ?: now
        val currentPending = pendingImage
        var finalPath = imagePath
        var finalTone = if (imagePath.isBlank()) 0 else imageTone

        if (currentPending != null) {
            val committed = FragranceImageStore.commit(context, currentPending.path, id)
            if (committed.isNotBlank()) {
                finalPath = committed
                finalTone = imageTone
                pendingImage = null
            }
        }

        onSave(
            Fragrance(
                id = id,
                name = name.trim(),
                house = house.trim(),
                family = family.trim(),
                concentration = concentration.trim(),
                sizeMl = sizeText.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                year = year.coerceIn(0, 2100),
                notes = notes.trim(),
                description = description.trim(),
                review = review.trim(),
                rating = rating.coerceIn(0, 5),
                createdAt = initial?.createdAt ?: now,
                imagePath = finalPath,
                imageTone = finalTone
            )
        )
    }

    val next = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
    val done = KeyboardActions(onDone = { focusManager.clearFocus() })

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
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
                    .padding(horizontal = 24.dp)
                    .padding(top = 20.dp, bottom = 150.dp)
            ) {
                BasicText(
                    text = if (isEditing) "编辑香气" else "新香气",
                    style = T.pageTitle
                )
                Spacer(Modifier.height(24.dp))

                if (preview != null) {
                    Image(
                        bitmap = preview,
                        contentDescription = "香水图片",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidPill(
                        backdrop = backdrop,
                        onClick = ::openPicker,
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        enabled = !processing,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        contentDescription = if (shownPath.isBlank()) "从相册添加图片" else "从相册更换图片"
                    ) {
                        GlyphIcon(
                            glyph = Glyph.IMAGE,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 1.4.dp
                        )
                        Spacer(Modifier.size(8.dp))
                        BasicText(
                            text = when {
                                processing -> "处理中"
                                shownPath.isBlank() -> "从相册"
                                else -> "更换图片"
                            },
                            style = T.button.copy(fontSize = 12.sp, letterSpacing = 1.0.sp)
                        )
                    }
                    LiquidPill(
                        backdrop = backdrop,
                        onClick = ::openSearch,
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        enabled = !processing,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        contentDescription = "搜索香水图片"
                    ) {
                        GlyphIcon(
                            glyph = Glyph.SEARCH,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 1.4.dp
                        )
                        Spacer(Modifier.size(8.dp))
                        BasicText(
                            text = "搜索图片",
                            style = T.button.copy(fontSize = 12.sp, letterSpacing = 1.0.sp)
                        )
                    }
                }

                if (imageError != null) {
                    Spacer(Modifier.height(10.dp))
                    BasicText(
                        text = imageError!!,
                        style = T.meta.copy(fontSize = 10.5.sp, color = Oxblood)
                    )
                }
                if (autoFillNote != null) {
                    Spacer(Modifier.height(10.dp))
                    BasicText(
                        text = autoFillNote!!,
                        style = T.meta.copy(fontSize = 10.5.sp, color = Secondary)
                    )
                }

                Spacer(Modifier.height(28.dp))

                LuxeField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "香水名称",
                    textStyle = T.inputLarge,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = next
                )

                Spacer(Modifier.height(28.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    LuxeField(
                        value = house,
                        onValueChange = { house = it },
                        placeholder = "品牌",
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = next
                    )
                    LuxeField(
                        value = family,
                        onValueChange = { family = it },
                        placeholder = "香调",
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = next
                    )
                }

                Spacer(Modifier.height(28.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    LuxeField(
                        value = concentration,
                        onValueChange = { concentration = it },
                        placeholder = "浓度",
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = next
                    )
                    LuxeField(
                        value = sizeText,
                        onValueChange = { value ->
                            sizeText = value.filter(Char::isDigit).take(4)
                        },
                        placeholder = "容量 ML",
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = done
                    )
                }

                Spacer(Modifier.height(30.dp))
                StarRating(
                    value = rating,
                    onValueChange = {
                        rating = it
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    starSize = 18.dp,
                    spacing = 5.dp
                )

                Spacer(Modifier.height(32.dp))
                LuxeField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "香调笔记",
                    singleLine = false,
                    minHeight = 86.dp,
                    textStyle = T.input.copy(fontSize = 15.sp, lineHeight = 25.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                    keyboardActions = done
                )

                Spacer(Modifier.height(28.dp))
                LuxeField(
                    value = review,
                    onValueChange = { review = it },
                    placeholder = "私人笔记",
                    singleLine = false,
                    minHeight = 108.dp,
                    textStyle = T.input.copy(fontSize = 15.sp, lineHeight = 25.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                    keyboardActions = done
                )

                if (isEditing && onDelete != null) {
                    Spacer(Modifier.height(32.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { confirmDelete = true }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            text = "删除这支香气",
                            style = T.meta.copy(color = Oxblood.copy(alpha = 0.82f))
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            LiquidPill(
                backdrop = backdrop,
                onClick = ::save,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
                enabled = canSave && !processing,
                contentDescription = if (isEditing) "保存修改" else "保存香气"
            ) {
                BasicText(
                    text = if (isEditing) "保存修改" else "保存香气",
                    style = T.button
                )
            }
        }

        if (showSearch) {
            ImageSearchOverlay(
                initialQuery = listOf(house.trim(), name.trim())
                    .filter { it.isNotBlank() }
                    .joinToString(" "),
                backdrop = backdrop,
                onDismiss = ::closeSearch,
                onSelect = ::useSearchResult
            )
        }
    }

    if (confirmDelete && initial != null && onDelete != null) {
        ConfirmDialog(
            title = "删除这支香气？",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                confirmDelete = false
                onDelete(initial.id)
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
