package com.evelolvetech.momproj.shared.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.evelolvetech.momproj.shared.design.text.DeferredText
import com.evelolvetech.momproj.shared.extensions.resolve

@Composable
fun DashboardTopLeftHeader(
    modifier: Modifier = Modifier,
    greetingMessage: DeferredText,
    fullName: String,
    userInitials: String,
    profileImageUrl: String? = null,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            modifier = Modifier,
            imageUrl = profileImageUrl,
            userInitials = userInitials,
            size = 40,
            onImageClick = onProfileClick
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = greetingMessage.resolve(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = fullName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}