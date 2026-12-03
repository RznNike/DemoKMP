package ru.rznnike.demokmp.app.ui.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
actual fun ImageGalleryDialog(
    showGallery: MutableState<Boolean>,
    content: @Composable (() -> Unit)
) = Dialog(
    onDismissRequest = { showGallery.value = false },
    properties = DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
    ),
    content = content
)