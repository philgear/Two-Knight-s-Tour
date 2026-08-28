package com.example.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.KnightTourEngine
import com.example.game.Position

import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFD4AF37),
                    background = Color(0xFF111111),
                    surface = Color(0xFF1C1C1C)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    GameScreen()
                }
            }
        }
    }
}

@Composable
fun GameScreen() {
    val engine = remember { KnightTourEngine(8) }
    var paths by remember { mutableStateOf(engine.getPaths()) }
    var activeKnight by remember { mutableStateOf(engine.getActiveKnight()) }
    var totalMoves by remember { mutableStateOf(0) }

    fun updateState() {
        paths = engine.getPaths()
        activeKnight = engine.getActiveKnight()
        totalMoves = paths.sumOf { it.size }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TWO KNIGHT'S TOUR",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.ExtraBold
            )
        )
        Text(
            text = "Pattern Explorer",
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color.Gray,
                letterSpacing = 2.sp
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Knight Selection
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(paths.size) { index ->
                Button(
                    onClick = { 
                        engine.setActiveKnight(index)
                        updateState()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (index == 0) Color(0xFFD4AF37) else Color(0xFFC0C0C0),
                        contentColor = Color.Black
                    ),
                    border = if (activeKnight == index) BorderStroke(2.dp, Color.White) else null
                ) {
                    Text("Knight ${index + 1}")
                }
            }
            if (paths.size < 2) {
                OutlinedButton(
                    onClick = { 
                        engine.addKnight()
                        updateState()
                    },
                    border = BorderStroke(1.dp, Color(0xFFD4AF37))
                ) {
                    Text("+ Add Knight", color = Color(0xFFD4AF37))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chess Board
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .background(Color(0xFF1C1C1C))
        ) {
            val boardSize = 8
            val grid = engine.getBoardState()
            
            Column {
                repeat(boardSize) { r ->
                    Row(modifier = Modifier.weight(1f)) {
                        repeat(boardSize) { c ->
                            val isDark = (r + c) % 2 == 1
                            val bgColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFF333333)
                            val knightIdx = grid[r][c]
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(bgColor)
                                    .clickable {
                                        if (engine.moveKnight(r, c)) {
                                            updateState()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (knightIdx != -1) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(
                                                color = if (knightIdx == 0) Color(0xFFD4AF37) else Color(0xFFC0C0C0),
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Controls
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { engine.reset(); updateState() }) {
                Text("Reset")
            }
            Button(onClick = { engine.undo(); updateState() }) {
                Text("Undo")
            }
            Button(
                onClick = { 
                    engine.autoCompleteStep()
                    updateState()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
            ) {
                Text("Auto Step", color = Color.Black)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Stats
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111111))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tour Statistics", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Moves: $totalMoves", color = Color.White)
                    Text("Remaining: ${64 - totalMoves}", color = Color.White)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111111)
@Composable
fun GameScreenPreview() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFD4AF37),
            background = Color(0xFF111111),
            surface = Color(0xFF1C1C1C)
        )
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            GameScreen()
        }
    }
}
