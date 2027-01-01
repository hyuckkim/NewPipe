package org.schabi.newpipe.fragments.list.comments

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.schabi.newpipe.R
import org.schabi.newpipe.extractor.comments.CommentsInfo
import org.schabi.newpipe.info_list.PipePipeComposeTheme
import java.util.function.IntConsumer

/** Displays the sort orders advertised by the comment service as a floating action button. */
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
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (orders.size == 2) {
                                    val next = (selected + 1) % orders.size
                                    selected = next
                                    onSortSelected.accept(next)
                                } else {
                                    menuExpanded = true
                                }
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_sort),
                                    contentDescription = null,
                                )
                            },
                            text = {
                                Text(
                                    text = currentLabel,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                )
                            },
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                        )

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

    fun update(info: CommentsInfo) {
        orders = info.sortOrders.map { title ->
            translatedTitle(title)
        }
        selected = info.sortOrder
        menuExpanded = false
        view.visibility = if (!info.isCommentsDisabled && orders.size > 1 &&
            selected in orders.indices
        ) View.VISIBLE else View.GONE
    }

    private fun translatedTitle(title: String): String = when (title) {
        // YouTube requests use Zulu to preserve original video titles.
        "Phezulu", "Top", "Top comments" -> view.context.getString(R.string.comments_sort_top)
        "Okusha", "Newest", "Newest first" -> view.context.getString(R.string.newest_first)
        else -> title
    }
}
