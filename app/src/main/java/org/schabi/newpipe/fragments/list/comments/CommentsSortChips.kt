package org.schabi.newpipe.fragments.list.comments

import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.schabi.newpipe.R
import org.schabi.newpipe.extractor.comments.CommentsInfo
import org.schabi.newpipe.info_list.PipePipeComposeTheme
import java.util.function.IntConsumer

/** Displays the sort orders advertised by the comment service as a compact floating pill button. */
class CommentsSortChips(
    private val view: ComposeView,
    private val onSortSelected: IntConsumer,
) {
    private var orders by mutableStateOf<List<String>>(emptyList())
    private var selected by mutableIntStateOf(-1)
    private var menuExpanded by mutableStateOf(false)

    init {
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent {
            PipePipeComposeTheme(view.context) {
                val currentLabel = orders.getOrNull(selected).orEmpty()
                if (orders.size > 1 && selected in orders.indices) {
                    Box {
                        Surface(
                            onClick = {
                                if (orders.size == 2) {
                                    val next = (selected + 1) % orders.size
                                    selected = next
                                    onSortSelected.accept(next)
                                } else {
                                    menuExpanded = true
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shadowElevation = 4.dp,
                            tonalElevation = 3.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sort),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = currentLabel,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            orders.forEachIndexed { index, title ->
                                DropdownMenuItem(
                                    text = { Text(title, fontSize = 13.sp) },
                                    onClick = {
                                        menuExpanded = false
                                        if (index != selected) {
                                            selected = index
                                            onSortSelected.accept(index)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun update(info: CommentsInfo): Boolean {
        orders = info.sortOrders.map { title ->
            translatedTitle(title)
        }
        selected = info.sortOrder
        menuExpanded = false
        val visible = !info.isCommentsDisabled && orders.size > 1 &&
            selected in orders.indices
        view.visibility = if (visible) View.VISIBLE else View.GONE
        return visible
    }

    private fun translatedTitle(title: String): String = when (title) {
        // YouTube requests use Zulu to preserve original video titles.
        "Phezulu", "Top", "Top comments" -> view.context.getString(R.string.comments_sort_top)
        "Okusha", "Newest", "Newest first" -> view.context.getString(R.string.newest_first)
        else -> title
    }
}
