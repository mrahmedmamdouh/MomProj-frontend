package com.evelolvetech.momproj.shared.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomBarItem(
    val id: String,
    val icon: ImageVector,
    val label: String,
    val contentDescription: String = label,
    val badge: String? = null,
    val onClick: () -> Unit
)

@Composable
fun StandardBottomBar(
    modifier: Modifier = Modifier,
    items: List<BottomBarItem>,
    selectedIndex: Int
) {
    NavigationBar(
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = index == selectedIndex,
                onClick = item.onClick,
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badge != null) {
                                Badge {
                                    Text(item.badge)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.contentDescription
                        )
                    }
                },
                label = { Text(item.label) }
            )
        }
    }
}
