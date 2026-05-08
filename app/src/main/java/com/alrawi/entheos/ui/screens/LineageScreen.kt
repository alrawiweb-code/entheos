package com.alrawi.entheos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.LineageNode
import com.alrawi.entheos.data.lineageTrees
import com.alrawi.entheos.data.traditions
import com.alrawi.entheos.ui.components.GoldDivider
import com.alrawi.entheos.ui.components.LineageTreeView
import com.alrawi.entheos.ui.components.TactileTraditionStrip
import com.alrawi.entheos.ui.theme.*

@Composable
fun LineageScreen(
    traditionId: String? = null,
    onTeacherSelected: ((teacherName: String, traditionId: String) -> Unit)? = null,
) {
    var selectedIndex by remember {
        val initialIndex = lineageTrees.indexOfFirst { it.traditionId == traditionId }.coerceAtLeast(0)
        mutableIntStateOf(initialIndex)
    }
    val selectedTree = lineageTrees[selectedIndex]
    val scrollState = rememberScrollState()

    // Ensure we scroll to the top when the tradition changes, on first load, or when screen is restored
    LaunchedEffect(selectedIndex, Unit) {
        scrollState.scrollTo(0)
    }

    // Pull tradition description from TraditionData if available
    val traditionDescription = traditions
        .find { it.id == selectedTree.traditionId }
        ?.description ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 32.dp, vertical = 32.dp),
    ) {
        // Tactile Strip for switching lineages
        TactileTraditionStrip(
            items = lineageTrees,
            initialIndex = selectedIndex,
            itemLabel = { it.traditionName },
            onItemSelected = { index ->
                selectedIndex = index
            }
        )

        Spacer(Modifier.height(32.dp))

        // Header
        Text(
            text = "LINEAGE",
            style = Entheos.typography.labelUI,
            color = MutedText,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = selectedTree.traditionName,
            style = Entheos.typography.displayLarge,
            color = PrimaryText,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = selectedTree.era,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
            ),
            color = SecondaryText,
        )

        // Tradition description
        if (traditionDescription.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = traditionDescription,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                ),
                color = MutedText,
            )
        }

        Spacer(Modifier.height(32.dp))

        GoldDivider()

        Spacer(Modifier.height(48.dp))

        // Selected tradition tree — interactive with teacher navigation
        LineageTreeView(
            tree = selectedTree,
            onTeacherTap = onTeacherSelected?.let { callback ->
                { node: LineageNode -> callback(node.name, selectedTree.traditionId) }
            },
        )

    }
}
