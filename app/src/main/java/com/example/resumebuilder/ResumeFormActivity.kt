package com.example.resumebuilder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ResumeFormActivity : ComponentActivity() {

    lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DBHelper(this)

        val templateName = intent.getStringExtra("template") ?: "Modern Corporate"

        // Dynamically deduce the structural blueprint type based on chosen layout template name
        val layoutType = when {
            templateName.contains("Creative") || templateName.contains("Premium") || templateName.contains("MBA") -> 2
            templateName.contains("Minimalist") || templateName.contains("Vibrant") -> 3
            templateName.contains("Technical") || templateName.contains("Silicon") -> 4
            else -> 1 // Default Standard linear format layout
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
                ResumeFormScreen(
                    template = templateName,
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
    fun ResumeFormScreen(
        template: String,
        layoutType: Int,
        hasHeaderBlock: Boolean,
        hasCircularAvatar: Boolean,
        hasAccentColor: Boolean
    ) {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var linkedin by remember { mutableStateOf("") }
        var github by remember { mutableStateOf("") }

        var objective by remember { mutableStateOf("") }
        var education by remember { mutableStateOf("") }
        var skills by remember { mutableStateOf("") }
        var experience by remember { mutableStateOf("") }
        var projects by remember { mutableStateOf("") }

        var certificates by remember { mutableStateOf("") }
        var achievements by remember { mutableStateOf("") }
        var languages by remember { mutableStateOf("") }
        var hobbies by remember { mutableStateOf("") }

        var expandedSection by remember { mutableStateOf(0) } // 0: Contact, 1: Professional, 2: Extras

        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            template.uppercase(),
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
                // Background Ambient Glows
                Box(modifier = Modifier.size(250.dp).offset((-80).dp, 100.dp).blur(100.dp).background(Color(0xFF00E5FF).copy(alpha = 0.12f), CircleShape))
                Box(modifier = Modifier.size(250.dp).align(Alignment.BottomEnd).offset(80.dp, (-40).dp).blur(100.dp).background(Color(0xFF00E676).copy(alpha = 0.12f), CircleShape))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // SECTION 1: PERSONAL & CONTACT CARD
                    FormAccordionCard(
                        title = "Personal Details",
                        icon = Icons.Default.Person,
                        isExpanded = expandedSection == 0,
                        onHeaderClick = { expandedSection = if (expandedSection == 0) -1 else 0 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResumeField("Full Name", name, Icons.Default.Person, false) { name = it }
                            ResumeField("Email Address", email, Icons.Default.Email, false) { email = it }
                            ResumeField("Phone Number", phone, Icons.Default.Phone, false) { phone = it }
                            ResumeField("Location City", location, Icons.Default.LocationOn, false) { location = it }
                            ResumeField("LinkedIn Link", linkedin, Icons.Default.Share, false) { linkedin = it }
                            ResumeField("GitHub Link", github, Icons.Default.Code, false) { github = it }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // SECTION 2: EXPERIENCE & CORE SKILLS CARD
                    FormAccordionCard(
                        title = "Professional Experience",
                        icon = Icons.Default.Build,
                        isExpanded = expandedSection == 1,
                        onHeaderClick = { expandedSection = if (expandedSection == 1) -1 else 1 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResumeField("Career Objective", objective, Icons.Default.Star, true) { objective = it }
                            ResumeField("Education Background", education, Icons.Default.List, true) { education = it }
                            ResumeField("Technical Skills", skills, Icons.Default.CheckCircle, true) { skills = it }
                            ResumeField("Work Experience", experience, Icons.Default.Info, true) { experience = it }
                            ResumeField("Personal Projects", projects, Icons.Default.Home, true) { projects = it }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // SECTION 3: ADDITIONS & ACCOMPLISHMENTS CARD
                    FormAccordionCard(
                        title = "Certificates & Achievements",
                        icon = Icons.Default.ThumbUp,
                        isExpanded = expandedSection == 2,
                        onHeaderClick = { expandedSection = if (expandedSection == 2) -1 else 2 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResumeField("Certificates", certificates, Icons.Default.AddCircle, true) { certificates = it }
                            ResumeField("Achievements", achievements, Icons.Default.Star, true) { achievements = it }
                            ResumeField("Languages Known", languages, Icons.Default.Menu, false) { languages = it }
                            ResumeField("Hobbies", hobbies, Icons.Default.Favorite, false) { hobbies = it }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    // Interactive Generation Trigger Button
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(CyberGradient, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = {
                            val intent = Intent(this@ResumeFormActivity, ResumePreviewActivity::class.java).apply {
                                putExtra("template", template)
                                putExtra("layoutType", layoutType)
                                putExtra("hasHeaderBlock", hasHeaderBlock)
                                putExtra("hasCircularAvatar", hasCircularAvatar)
                                putExtra("hasAccentColor", hasAccentColor)
                                putExtra("name", name)
                                putExtra("email", email)
                                putExtra("phone", phone)
                                putExtra("location", location)
                                putExtra("linkedin", linkedin)
                                putExtra("github", github)
                                putExtra("objective", objective)
                                putExtra("education", education)
                                putExtra("skills", skills)
                                putExtra("experience", experience)
                                putExtra("projects", projects)
                                putExtra("certificates", certificates)
                                putExtra("achievements", achievements)
                                putExtra("languages", languages)
                                putExtra("hobbies", hobbies)
                            }
                            startActivity(intent)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BUILD & PREVIEW", color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }

    @Composable
    fun FormAccordionCard(
        title: String,
        icon: ImageVector,
        isExpanded: Boolean,
        onHeaderClick: () -> Unit,
        content: @Composable () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (isExpanded) listOf(Color(0xFF00E5FF).copy(alpha = 0.3f), Color(0xFF00E676).copy(alpha = 0.1f))
                        else listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onHeaderClick() }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(if (isExpanded) Color(0xFF00E5FF).copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f), CircleShape)
                                .border(1.dp, if (isExpanded) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, null, tint = if (isExpanded) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(text = title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (isExpanded) Color(0xFF00E676) else Color.Gray
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(animationSpec = tween(300)) + fadeIn(),
                    exit = shrinkVertically(animationSpec = tween(300)) + fadeOut()
                ) {
                    Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
                        content()
                    }
                }
            }
        }
    }

    @Composable
    fun ResumeField(
        title: String,
        value: String,
        icon: ImageVector,
        isMultiline: Boolean,
        change: (String) -> Unit
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = change,
            label = { Text(title, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(icon, null, tint = Color(0xFF00E5FF).copy(alpha = 0.6f)) },
            minLines = if (isMultiline) 3 else 1,
            maxLines = if (isMultiline) 6 else 1,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00E5FF),
                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                focusedContainerColor = Color.White.copy(alpha = 0.02f),
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp)
        )
    }
}