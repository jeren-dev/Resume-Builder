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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class TemplateActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val templateName = intent.getStringExtra("template") ?: "Modern Corporate"

        val layoutType = when {
            templateName.contains("Creative") || templateName.contains("Premium") || templateName.contains("MBA") -> 2
            templateName.contains("Minimalist") || templateName.contains("Vibrant") -> 3
            templateName.contains("Technical") || templateName.contains("Silicon") -> 4
            else -> 1
        }

        val hasHeaderBlock = templateName.contains("Corporate") || templateName.contains("Technical") || templateName.contains("Premium") || templateName.contains("Vibrant") || templateName.contains("MBA")
        val hasCircularAvatar = templateName.contains("Creative") || templateName.contains("Technical") || templateName.contains("Silicon") || templateName.contains("Vibrant")
        val hasAccentColor = !templateName.contains("Minimalist") && !templateName.contains("ATS") && !templateName.contains("Silicon") && !templateName.contains("Classic")

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    secondary = Color(0xFF00E676),
                    background = Color(0xFF0B121F),
                    surface = Color(0xFF1E293B)
                )
            ) {
                TemplateScreen(
                    name = templateName,
                    layoutType = layoutType,
                    hasHeaderBlock = hasHeaderBlock,
                    hasCircularAvatar = hasCircularAvatar,
                    hasAccentColor = hasAccentColor
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TemplateScreen(
        name: String,
        layoutType: Int,
        hasHeaderBlock: Boolean,
        hasCircularAvatar: Boolean,
        hasAccentColor: Boolean
    ) {
        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val btnScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = tween(durationMillis = 100),
            label = "actionBtnScale"
        )

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "TEMPLATE PREVIEW",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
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
                Box(modifier = Modifier.size(240.dp).offset((-60).dp, 120.dp).blur(90.dp).background(Color(0xFF00E5FF).copy(alpha = 0.12f), CircleShape))
                Box(modifier = Modifier.size(240.dp).align(Alignment.BottomEnd).offset(60.dp, (-60).dp).blur(90.dp).background(Color(0xFF00E676).copy(alpha = 0.12f), CircleShape))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF00E676).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .border(0.5.dp, Color(0xFF00E676).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("SELECTED LAYOUT", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(bottom = 20.dp)
                            .background(Color.White, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        when (layoutType) {
                            2 -> DetailSideBarPreview(name, hasAccentColor)
                            3 -> DetailMinimalistPreview(name, hasAccentColor)
                            4 -> DetailGridBlockPreview(name)
                            else -> DetailStandardLinearPreview(name, hasHeaderBlock, hasAccentColor)
                        }
                    }

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .scale(btnScale)
                            .background(CyberGradient, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(interactionSource = interactionSource, indication = null) {
                                startActivity(
                                    Intent(this@TemplateActivity, ResumeFormActivity::class.java).apply {
                                        putExtra("template", name)
                                    }
                                )
                            },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = {
                            startActivity(
                                Intent(this@TemplateActivity, ResumeFormActivity::class.java).apply {
                                    putExtra("template", name)
                                }
                            )
                        }
                    ) {
                        Text(
                            text = "FILL DETAILS & EXPORT",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    // --- RENDER STRUCTURAL SCHEMATICS 1: STANDARD LINEAR (ALL FIELDS SHOWING) ---
    @Composable
    fun DetailStandardLinearPreview(name: String, hasHeaderBlock: Boolean, useAccent: Boolean) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (hasHeaderBlock) {
                    Box(modifier = Modifier.size(34.dp).background(Color(0xFF1E293B), RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                        Text("DA", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text("JERRY", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text("New Delhi, India • info@domain.com • +91 11 0000 0000", color = Color.Gray, fontSize = 9.sp)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.LightGray.copy(alpha = 0.5f))

            DetailContentBlock("PROFESSIONAL SUMMARY", useAccent, 35.dp)
            Spacer(modifier = Modifier.height(10.dp))
            DetailContentBlock("PROFESSIONAL EXPERIENCE", useAccent, 75.dp)
            Spacer(modifier = Modifier.height(10.dp))
            DetailContentBlock("SKILLS", useAccent, 25.dp)
            Spacer(modifier = Modifier.height(10.dp))
            DetailContentBlock("EDUCATION", useAccent, 25.dp)
            Spacer(modifier = Modifier.height(10.dp))
            DetailContentBlock("CERTIFICATES & ACHIEVEMENTS", useAccent, 25.dp)
        }
    }

    // --- RENDER STRUCTURAL SCHEMATICS 2: ASYMMETRIC SIDEBAR (ALL FIELDS SHOWING) ---
    @Composable
    fun DetailSideBarPreview(name: String, useAccent: Boolean) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Sidebar Structural Column (Photo, Skills, Education)
            Column(modifier = Modifier.weight(0.35f).fillMaxHeight().background(Color(0xFFF8FAFC)).padding(8.dp)) {
                Box(modifier = Modifier.size(44.dp).background(Color.LightGray, CircleShape))
                Spacer(modifier = Modifier.height(14.dp))

                DetailContentBlock("SKILLS", useAccent, 60.dp)
                Spacer(modifier = Modifier.height(14.dp))
                DetailContentBlock("EDUCATION", useAccent, 60.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))

            // Main Context Structural Column (Name, Summary, Experience, Achievements)
            Column(modifier = Modifier.weight(0.65f)) {
                Text("JERRY", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text("Senior Executive Profile Layout", color = if(useAccent) Color(0xFF00838F) else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color.LightGray.copy(alpha = 0.5f))

                DetailContentBlock("PROFESSIONAL SUMMARY", useAccent, 35.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("PROFESSIONAL EXPERIENCE", useAccent, 85.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("CERTIFICATES & ACHIEVEMENTS", useAccent, 40.dp)
            }
        }
    }

    // --- RENDER STRUCTURAL SCHEMATICS 3: MINIMALIST CENTERED (ALL FIELDS SHOWING) ---
    @Composable
    fun DetailMinimalistPreview(name: String, useAccent: Boolean) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("JERRY", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = 1.5.sp)
            Text("Bengaluru, IN • portfolio.dev • designer@domain.com", color = Color.Gray, fontSize = 9.sp)
            Box(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(0.3f).height(2.dp).background(Color(0xFF00838F)))

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                DetailContentBlock("PROFESSIONAL SUMMARY", useAccent, 35.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("PROFESSIONAL EXPERIENCE", useAccent, 75.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("SKILLS", useAccent, 25.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("EDUCATION", useAccent, 25.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DetailContentBlock("CERTIFICATES & ACHIEVEMENTS", useAccent, 25.dp)
            }
        }
    }

    // --- RENDER STRUCTURAL SCHEMATICS 4: GRID BLOCK GRAPHIC (ALL FIELDS SHOWING) ---
    @Composable
    fun DetailGridBlockPreview(name: String) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0F172A)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(28.dp).background(Color.White, CircleShape))
                Spacer(modifier = Modifier.width(10.dp))
                Text("JERRY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))

            DetailContentBlock("PROFESSIONAL SUMMARY", true, 35.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.weight(1f)) {
                    DetailContentBlock("PROFESSIONAL EXPERIENCE", true, 75.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailContentBlock("SKILLS", false, 35.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    DetailContentBlock("EDUCATION", false, 45.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailContentBlock("CERTIFICATES & ACHIEVEMENTS", true, 65.dp)
                }
            }
        }
    }

    @Composable
    fun DetailContentBlock(title: String, useAccent: Boolean, height: androidx.compose.ui.unit.Dp) {
        Text(title, color = if (useAccent) Color(0xFF00838F) else Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Box(modifier = Modifier.fillMaxWidth().padding(top = 3.dp).height(height).background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp)))
    }
}