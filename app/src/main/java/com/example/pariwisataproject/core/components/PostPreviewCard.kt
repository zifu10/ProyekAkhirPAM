package com.example.pariwisataproject.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pariwisataproject.core.model.Post

@Composable
fun PostPreviewCard(
    post: Post,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(160.dp)
            .padding(4.dp)
    ) {

        AsyncImage(
            model = post.image_url,
            contentDescription = "Post Image",
            modifier = Modifier
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = post.content.take(30) + if (post.content.length > 30) "..." else "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
    }
}
