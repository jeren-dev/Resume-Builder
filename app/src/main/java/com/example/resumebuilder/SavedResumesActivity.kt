package com.example.resumebuilder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SavedResumesActivity : ComponentActivity() {

    lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DBHelper(this)

        // Read saved resumes filtered by current user from your SQLite DB
        val currentUserId = db.getUserId()
        val savedList = mutableListOf<SavedResumeItem>()

        val cursor = db.readableDatabase.rawQuery(
            "SELECT id, name, template, created_date FROM resumes WHERE user_id = ? ORDER BY id DESC",
            arrayOf(currentUserId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                savedList.add(
                    SavedResumeItem(
                        id = cursor.getInt(0),
                        name = cursor.getString(1) ?: "Untitled Resume",
                        template = cursor.getString(2) ?: "Modern Template",
                        date = cursor.getString(3) ?: "Unknown Date"
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    secondary = Color(0xFF00E676),
                    background = Color(0xFF0B121F),
                    surface = Color(0xFF1E293B),
                )
            ) {
                SavedResumesScreen(savedList)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SavedResumesScreen(resumes: List<SavedResumeItem>) {
        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "MY RESUMES",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                brush = CyberGradient
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF00E5FF))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF070B19))
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGradient)
                    .padding(padding)
            ) {
                // Background neon aesthetics
                Box(modifier = Modifier.size(220.dp).offset((-60).dp, 60.dp).blur(90.dp).background(Color(0xFF00E5FF).copy(alpha = 0.1f), CircleShape))
                Box(modifier = Modifier.size(220.dp).align(Alignment.BottomEnd).offset(60.dp, 60.dp).blur(90.dp).background(Color(0xFF00E676).copy(alpha = 0.1f), CircleShape))

                if (resumes.isEmpty()) {
                    EmptyStateComponent()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                    ) {
                        items(resumes) { resume ->
                            ResumeGlassCard(resume)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ResumeGlassCard(resume: SavedResumeItem) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.98f else 1f,
            animationSpec = tween(durationMillis = 100),
            label = "cardPressAnim"
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.02f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        val intent = Intent(this@SavedResumesActivity, TemplateActivity::class.java).apply {
                            putExtra("resume_id", resume.id)
                            putExtra("template", resume.template)
                        }
                        startActivity(intent)
                    }
                ),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color(0xFF00E5FF).copy(alpha = 0.08f), CircleShape)
                        .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Description, null, tint = Color(0xFF00E5FF), modifier = Modifier.size(24.dp))
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = resume.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(text = resume.template, color = Color(0xFF00E676), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 2.dp))
                    Text(text = "Saved: ${resume.date}", color = Color.Gray, fontSize = 11.sp)
                }

                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Export View",
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    @Composable
    fun EmptyStateComponent() {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.4f),
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No Resumes Created Yet",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Head back to the dashboard to select a layout and kickstart your creation profile.",
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    data class SavedResumeItem(
        val id: Int,
        val name: String,
        val template: String,
        val date: String
    )
}