package com.official.tinytrio.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Space the board can use. */
class PaneInfo(val landscape: Boolean, val width: Dp, val height: Dp)

/**
 * Shared layout for the three games.
 * - Portrait / narrow: [header] on top, [board] below; the board gets the width and the height left under the header.
 * - Landscape / tablet-wide: [header] on the left, [board] centred on the right, so the board stays square and fully visible.
 */
@Composable
fun GamePanes(
    header: @Composable ColumnScope.() -> Unit,
    board: @Composable (PaneInfo) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val totalW = maxWidth
        val totalH = maxHeight
        val wide = totalW >= 560.dp && totalW > totalH
        if (wide) {
            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()).widthIn(max = 400.dp).fillMaxWidth().padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = header,
                    )
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        board(PaneInfo(true, (totalW - 48.dp) / 2, totalH - 24.dp))
                    }
                }
            }
        } else {
            var headerPx by remember { mutableIntStateOf(0) }
            val headerDp = with(LocalDensity.current) { headerPx.toDp() }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.widthIn(max = 400.dp).fillMaxWidth().onSizeChanged { headerPx = it.height },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = header,
                )
                Box(Modifier.padding(top = 12.dp, bottom = 24.dp), contentAlignment = Alignment.TopCenter) {
                    board(PaneInfo(false, totalW - 32.dp, totalH - headerDp - 36.dp))
                }
            }
        }
    }
}
