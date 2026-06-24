package com.pictionary.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pictionary.app.ui.components.GradientBackground
import com.pictionary.app.ui.theme.AccentCoral
import com.pictionary.app.ui.theme.AccentMint
import com.pictionary.app.ui.theme.AccentYellow
import com.pictionary.app.ui.theme.TextLight

@Composable
fun HomeScreen(
    onStartGame: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(600),
        label = "homeScale",
    )

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(32.dp)
                .scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Brush,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = AccentYellow,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Pictionary",
                style = MaterialTheme.typography.displayLarge,
                color = TextLight,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Draw, guess, and score!\nPass the phone to the drawer.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextLight.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = AccentMint,
            )
            Spacer(modifier = Modifier.height(48.dp))
            androidx.compose.material3.Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = AccentCoral,
                    contentColor = TextLight,
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            ) {
                Text(
                    text = "Start Game",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}
