package com.evelolvetech.momproj.shared.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.evelolvetech.momproj.R

data class BottomNavigationItem(
    val icon: ImageVector,
    val label: String,
    val isSelected: Boolean = false,
    val isEnabled: Boolean = true,
    val contentDescription: String = label,
    val badge: String? = null,
    val onClick: () -> Unit = {}
)

@Composable
fun StandardBottomNavigationBar(
    modifier: Modifier = Modifier,
    items: List<BottomNavigationItem>
) {
    NavigationBar(
        modifier = modifier
    ) {
        items.forEach { item ->
            NavigationBarItem(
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
                label = { Text(item.label) },
                selected = item.isSelected,
                onClick = item.onClick,
                enabled = item.isEnabled
            )
        }
    }
}