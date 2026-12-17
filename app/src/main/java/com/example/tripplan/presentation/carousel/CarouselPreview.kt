package com.example.tripplan.presentation.carousel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun CarouselDemo(modifier: Modifier = Modifier) {
    val colors = listOf(Color(0xFF4F6D7A), Color(0xFFDE8F6E), Color(0xFF8B9D77), Color(0xFF9C7AA1), Color(0xFFD1A85C))
    ThreeDCardCarousel(items = (0 until 20).toList(), state = rememberCarouselState(), key = { it }, modifier = modifier) { item ->
        Box(Modifier.fillMaxSize().background(colors[item % colors.size], RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Text("여행 카드 ${item + 1}", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 450)
@Composable
private fun CarouselDemoPreview() { MaterialTheme { CarouselDemo() } }
