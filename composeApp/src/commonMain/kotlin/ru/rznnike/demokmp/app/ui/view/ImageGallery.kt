package ru.rznnike.demokmp.app.ui.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import com.github.panpf.zoomimage.CoilZoomAsyncImage
import org.jetbrains.compose.resources.painterResource
import ru.rznnike.demokmp.generated.resources.Res
import ru.rznnike.demokmp.generated.resources.ic_image_placeholder

@Composable
fun ImageGallery(
    showGallery: MutableState<Boolean>,
    items: List<String>,
    startIndex: Int = 0
) {
    if (showGallery.value) {
        ImageGalleryDialog(
            showGallery = showGallery
        ) {
            val pagerState = rememberPagerState(
                initialPage = startIndex
            ) { items.size }
            HorizontalPager(
                modifier = Modifier.fillMaxSize(),
                state = pagerState,
                beyondViewportPageCount = 1,
                overscrollEffect = null
            ) { page ->
                val placeholder = painterResource(Res.drawable.ic_image_placeholder)
                CoilZoomAsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = items[page],
                    placeholder = placeholder,
                    error = placeholder,
                    contentDescription = null,
                    onTap = { showGallery.value = false }
                )
            }
        }
    }
}

@Composable
expect fun ImageGalleryDialog(
    showGallery: MutableState<Boolean>,
    content: @Composable (() -> Unit)
)