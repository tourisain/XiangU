package com.tourisain.xiangu

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.tourisain.xiangu.data.Fragrance
import com.tourisain.xiangu.data.FragranceImageStore
import com.tourisain.xiangu.data.FragranceStore
import com.tourisain.xiangu.data.SortOrder
import com.tourisain.xiangu.ui.AtelierBackground
import com.tourisain.xiangu.ui.DetailScreen
import com.tourisain.xiangu.ui.EditorScreen
import com.tourisain.xiangu.ui.HomeScreen
import com.tourisain.xiangu.ui.SettingsScreen

private const val HOME = "home"
private const val DETAIL = "detail"
private const val EDITOR = "editor"
private const val SETTINGS = "settings"

@Composable
fun XiangUApp() {
    val context = LocalContext.current
    val store = remember { FragranceStore(context) }
    val backdrop = rememberLayerBackdrop()
    val fragrances = remember {
        val initial = store.seedDefaultsIfNeeded(store.load())
        mutableStateListOf<Fragrance>().apply { addAll(initial) }
    }

    var screen by rememberSaveable { mutableStateOf(HOME) }
    var selectedId by rememberSaveable { mutableStateOf(-1L) }
    var sortOrder by remember { mutableStateOf(store.sortOrder) }
    var editorTone by remember { mutableStateOf<Color?>(null) }

    val selected = fragrances.firstOrNull { it.id == selectedId }
    val activeTone = when (screen) {
        DETAIL -> selected?.imageTone?.takeIf { it != 0 }?.let { Color(it) }
        EDITOR -> editorTone
        else -> null
    }

    fun goHome() {
        selectedId = -1L
        editorTone = null
        screen = HOME
    }

    BackHandler(enabled = screen != HOME) {
        when (screen) {
            EDITOR -> {
                if (selectedId > 0L && selected != null) {
                    screen = DETAIL
                } else {
                    goHome()
                }
            }
            else -> goHome()
        }
    }

    fun save(fragrance: Fragrance) {
        val index = fragrances.indexOfFirst { it.id == fragrance.id }
        if (index >= 0) {
            val previous = fragrances[index]
            if (previous.imagePath.isNotBlank() && previous.imagePath != fragrance.imagePath) {
                FragranceImageStore.delete(previous.imagePath)
            }
            fragrances[index] = fragrance
        } else {
            fragrances.add(fragrance)
        }
        store.save(fragrances)
        selectedId = fragrance.id
        screen = DETAIL
    }

    fun delete(id: Long) {
        fragrances.firstOrNull { it.id == id }?.imagePath?.let(FragranceImageStore::delete)
        fragrances.removeAll { it.id == id }
        store.save(fragrances)
        goHome()
    }

    Box(Modifier.fillMaxSize()) {
        AtelierBackground(backdrop = backdrop, accent = activeTone)

        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val enteringLibrary = targetState == HOME
                if (enteringLibrary) {
                    (fadeIn(tween(220)) togetherWith
                            (slideOutHorizontally(tween(260)) { it / 16 } + fadeOut(tween(200))))
                } else {
                    ((slideInHorizontally(tween(280)) { it / 16 } + fadeIn(tween(220))) togetherWith
                            fadeOut(tween(170)))
                }
            },
            label = "xiangu-screens",
            modifier = Modifier.fillMaxSize()
        ) { target ->
            when (target) {
                DETAIL -> {
                    if (selected != null) {
                        DetailScreen(
                            fragrance = selected,
                            backdrop = backdrop,
                            onBack = ::goHome,
                            onEdit = {
                                editorTone = selected.imageTone
                                    .takeIf { it != 0 }
                                    ?.let { Color(it) }
                                screen = EDITOR
                            }
                        )
                    }
                }

                EDITOR -> {
                    EditorScreen(
                        initial = selected,
                        backdrop = backdrop,
                        onToneChange = { editorTone = it },
                        onBack = {
                            if (selected != null) screen = DETAIL else goHome()
                        },
                        onSave = ::save,
                        onDelete = { id -> delete(id) }
                    )
                }

                SETTINGS -> {
                    SettingsScreen(
                        sortOrder = sortOrder,
                        fragranceCount = fragrances.size,
                        backdrop = backdrop,
                        onBack = ::goHome,
                        onSortChange = {
                            sortOrder = it
                            store.sortOrder = it
                        },
                        onClearCollection = {
                            fragrances.forEach { FragranceImageStore.delete(it.imagePath) }
                            fragrances.clear()
                            store.clear()
                            goHome()
                        }
                    )
                }

                else -> {
                    HomeScreen(
                        fragrances = fragrances,
                        sortOrder = sortOrder,
                        backdrop = backdrop,
                        onOpenFragrance = { id ->
                            selectedId = id
                            screen = DETAIL
                        },
                        onAddFragrance = {
                            selectedId = -1L
                            editorTone = null
                            screen = EDITOR
                        },
                        onOpenSettings = { screen = SETTINGS }
                    )
                }
            }
        }
    }
}
