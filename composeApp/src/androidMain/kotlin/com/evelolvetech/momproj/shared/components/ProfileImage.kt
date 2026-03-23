package com.evelolvetech.momproj.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import android.util.Base64

@Composable
fun ProfileImage(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    userInitials: String,
    size: Int = 40,
    onImageClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .clickable { onImageClick() },
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            val model: Any = if (imageUrl.startsWith("data:image")) {
                try {
                    val base64Index = imageUrl.indexOf(",")
                    val dataPart = if (base64Index != -1) imageUrl.substring(base64Index + 1) else imageUrl
                    Base64.decode(dataPart, Base64.DEFAULT)
                } catch (_: Exception) {
                    imageUrl
                }
            } else imageUrl
            
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(model)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Image",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                loading = {
                    InitialsView(userInitials = userInitials, size = size)
                },
                error = {
                    InitialsView(userInitials = userInitials, size = size)
                }
            )
        } else {
            InitialsView(userInitials = userInitials, size = size)
        }
    }
}

@Composable
private fun InitialsView(
    userInitials: String,
    size: Int
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.primary,
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = userInitials,
            color = Color.White,
            style = when {
                size >= 80 -> MaterialTheme.typography.headlineLarge
                size >= 60 -> MaterialTheme.typography.headlineMedium
                size >= 40 -> MaterialTheme.typography.titleMedium
                else -> MaterialTheme.typography.labelMedium
            },
            fontWeight = FontWeight.Bold
        )
    }
}