package com.example.resumebuilder

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

class ResumePreviewActivity : ComponentActivity() {

    var name = ""
    var email = ""
    var phone = ""
    var location = ""
    var linkedin = ""
    var github = ""
    var objective = ""
    var education = ""
    var skills = ""
    var experience = ""
    var projects = ""
    var certificates = ""
    var achievements = ""
    var languages = ""
    var hobbies = ""
    var template = ""

    var layoutType = 1
    var hasHeaderBlock = false
    var hasCircularAvatar = false
    var hasAccentColor = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        template = intent.getStringExtra("template") ?: "Resume"
        layoutType = intent.getIntExtra("layoutType", 1)
        hasHeaderBlock = intent.getBooleanExtra("hasHeaderBlock", false)
        hasCircularAvatar = intent.getBooleanExtra("hasCircularAvatar", false)
        hasAccentColor = intent.getBooleanExtra("hasAccentColor", false)

        name = intent.getStringExtra("name") ?: ""
        email = intent.getStringExtra("email") ?: ""
        phone = intent.getStringExtra("phone") ?: ""
        location = intent.getStringExtra("location") ?: ""
        linkedin = intent.getStringExtra("linkedin") ?: ""
        github = intent.getStringExtra("github") ?: ""
        objective = intent.getStringExtra("objective") ?: ""
        education = intent.getStringExtra("education") ?: ""
        skills = intent.getStringExtra("skills") ?: ""
        experience = intent.getStringExtra("experience") ?: ""
        projects = intent.getStringExtra("projects") ?: ""
        certificates = intent.getStringExtra("certificates") ?: ""
        achievements = intent.getStringExtra("achievements") ?: ""
        languages = intent.getStringExtra("languages") ?: ""
        hobbies = intent.getStringExtra("hobbies") ?: ""

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    secondary = Color(0xFF00E676),
                    background = Color(0xFF0B121F),
                    surface = Color(0xFF1E293B)
                )
            ) {
                PreviewScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PreviewScreen() {
        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = tween(durationMillis = 100),
            label = "btnScale"
        )

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "LIVE EXPORT PREVIEW",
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
                Box(modifier = Modifier.size(250.dp).offset((-60).dp, 40.dp).blur(100.dp).background(Color(0xFF00E5FF).copy(alpha = 0.12f), CircleShape))
                Box(modifier = Modifier.size(250.dp).align(Alignment.BottomEnd).offset(60.dp, 60.dp).blur(100.dp).background(Color(0xFF00E676).copy(alpha = 0.12f), CircleShape))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(20.dp)
                    ) {
                        when (layoutType) {
                            2 -> SideBarPreviewSheet()
                            3 -> MinimalistPreviewSheet()
                            4 -> GridBlockPreviewSheet()
                            else -> StandardLinearPreviewSheet()
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .scale(scale)
                            .background(CyberGradient, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(interactionSource = interactionSource, indication = null) { generatePDF() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = { generatePDF() }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EXPORT & SAVE HIGH RES PDF", color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    // --- SHEET PREVIEW 1: STANDARD LINEAR RENDER (ALL FIELDS SHOWING) ---
    @Composable
    fun StandardLinearPreviewSheet() {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (hasHeaderBlock) {
                    Box(modifier = Modifier.size(44.dp).background(Color(0xFF1E293B), RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                        Text(name.take(2).uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(name.ifEmpty { "YOUR FULL NAME" }, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text("$email • $phone • $location", color = Color.Gray, fontSize = 10.sp)
                    if (linkedin.isNotEmpty() || github.isNotEmpty()) {
                        Text("${if(linkedin.isNotEmpty()) "LinkedIn: $linkedin " else ""}${if(github.isNotEmpty()) "| GitHub: $github" else ""}", color = Color.Gray, fontSize = 9.sp)
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray)

            RenderSection("CAREER OBJECTIVE", objective)
            RenderSection("WORK EXPERIENCE", experience)
            RenderSection("TECHNICAL SKILLS", skills)
            RenderSection("EDUCATION BACKGROUND", education)
            RenderSection("PERSONAL PROJECTS", projects)
            RenderSection("CERTIFICATES", certificates)
            RenderSection("ACHIEVEMENTS", achievements)
            RenderSection("LANGUAGES KNOWN", languages)
            RenderSection("HOBBIES", hobbies)
        }
    }

    // --- SHEET PREVIEW 2: ASYMMETRIC SIDEBAR RENDER (ALL FIELDS SHOWING) ---
    @Composable
    fun SideBarPreviewSheet() {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Sidebar Panel Block
            Column(modifier = Modifier.weight(0.35f).background(Color(0xFFF8FAFC)).padding(8.dp)) {
                if (hasCircularAvatar) {
                    Box(modifier = Modifier.size(48.dp).background(Color.LightGray, CircleShape))
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Text("CONTACT DETAILS", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                // FIX: Changed 14.dp to 14.sp
                Text("$phone\n$location\n$email", color = Color.DarkGray, fontSize = 9.sp, lineHeight = 14.sp)

                if(linkedin.isNotEmpty()) Text("LI: $linkedin", color = Color.DarkGray, fontSize = 8.sp)
                if(github.isNotEmpty()) Text("GH: $github", color = Color.DarkGray, fontSize = 8.sp)

                Spacer(modifier = Modifier.height(14.dp))
                RenderSection("CORE SKILLS", skills, dense = true)
                RenderSection("EDUCATION HISTORY", education, dense = true)
                RenderSection("LANGUAGES", languages, dense = true)
                RenderSection("HOBBIES", hobbies, dense = true)
            }
            Spacer(modifier = Modifier.width(12.dp))

            // Main Column Block
            Column(modifier = Modifier.weight(0.65f)) {
                Text(name.ifEmpty { "YOUR FULL NAME" }, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray)

                RenderSection("PROFILE BRIEF", objective)
                RenderSection("PROFESSIONAL HISTORY", experience)
                RenderSection("KEY PROJECTS", projects)
                RenderSection("CERTIFICATES", certificates)
                RenderSection("ACHIEVEMENTS", achievements)
            }
        }
    }

    // --- SHEET PREVIEW 3: MINIMALIST CENTERED RENDER (ALL FIELDS SHOWING) ---
    @Composable
    fun MinimalistPreviewSheet() {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name.ifEmpty { "YOUR FULL NAME" }, color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 1.sp)
            Text("$email  |  $phone  |  $location", color = Color.Gray, fontSize = 10.sp)
            if(linkedin.isNotEmpty() || github.isNotEmpty()) {
                Text("$linkedin  •  $github", color = Color.Gray, fontSize = 9.sp)
            }
            Box(modifier = Modifier.padding(vertical = 10.dp).fillMaxWidth(0.25f).height(2.dp).background(Color(0xFF00838F)))

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                RenderSection("SUMMARY STRATEGY", objective)
                RenderSection("EXPERIENCE PROFILE", experience)
                RenderSection("TECHNICAL STACK", skills)
                RenderSection("ACADEMIC TIMELINE", education)
                RenderSection("PROJECT PORTFOLIO", projects)
                RenderSection("CREDENTIALS & CERTIFICATES", certificates)
                RenderSection("HONORS & ACHIEVEMENTS", achievements)
                RenderSection("LANGUAGES / HOBBIES", if(languages.isNotEmpty() || hobbies.isNotEmpty()) "$languages\n$hobbies" else "")
            }
        }
    }

    // --- SHEET PREVIEW 4: GRID BLOCK CONFIG (ALL FIELDS SHOWING) ---
    @Composable
    fun GridBlockPreviewSheet() {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0F172A)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(name.ifEmpty { "YOUR FULL NAME" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))

            RenderSection("SUMMARY", objective)
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    RenderSection("ENGINEERING STACK", skills)
                    RenderSection("TIMELINE PATHWAY", experience)
                    RenderSection("CERTIFICATES", certificates)
                    RenderSection("LANGUAGES Known", languages)
                }
                Column(modifier = Modifier.weight(1f)) {
                    RenderSection("PROJECT HUB", projects)
                    RenderSection("ACADEMICS", education)
                    RenderSection("ACHIEVEMENTS", achievements)
                    RenderSection("HOBBIES", hobbies)
                }
            }
        }
    }

    @Composable
    fun RenderSection(title: String, body: String, dense: Boolean = false) {
        if (body.isEmpty()) return
        Column(modifier = Modifier.padding(vertical = if (dense) 4.dp else 8.dp)) {
            Text(title, color = if (hasAccentColor) Color(0xFF00838F) else Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(body, color = Color.DarkGray, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }

    // --- OVERHAULED DYNAMIC MULTI-LAYOUT EXPORT ENGINE ---
    private fun generatePDF() {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 1100, 1).create() // Increased height to hold all data cleanly
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()

        var y = 60f
        val leftMargin = 50f
        val rightMargin = 545f
        val accentColor = if (hasAccentColor) android.graphics.Color.parseColor("#00838F") else android.graphics.Color.BLACK

        when (layoutType) {
            2 -> { // Asymmetric Sidebar PDF Engine
                paint.color = android.graphics.Color.parseColor("#F8FAFC")
                canvas.drawRect(0f, 0f, 190f, 1100f, paint)

                paint.color = android.graphics.Color.BLACK
                paint.textSize = 12f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("CONTACT DETAILS", 20f, y, paint)
                y += 20f

                paint.textSize = 9f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                if(phone.isNotEmpty()) { canvas.drawText("P: $phone", 20f, y, paint); y += 15f }
                if(email.isNotEmpty()) { canvas.drawText("E: $email", 20f, y, paint); y += 15f }
                if(location.isNotEmpty()) { canvas.drawText("L: $location", 20f, y, paint); y += 15f }
                if(linkedin.isNotEmpty()) { canvas.drawText("LI: $linkedin", 20f, y, paint); y += 15f }
                if(github.isNotEmpty()) { canvas.drawText("GH: $github", 20f, y, paint); y += 15f }

                val leftSections = listOfNotNull(
                    if (skills.isNotEmpty()) "CORE SKILLS" to skills else null,
                    if (education.isNotEmpty()) "EDUCATION" to education else null,
                    if (languages.isNotEmpty()) "LANGUAGES" to languages else null,
                    if (hobbies.isNotEmpty()) "HOBBIES" to hobbies else null
                )
                for ((title, body) in leftSections) {
                    y += 15f
                    paint.textSize = 11f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(title, 20f, y, paint)
                    y += 16f
                    paint.textSize = 9f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        canvas.drawText(line, 20f, y, paint)
                        y += 14f
                    }
                }

                // Main Right Panel Flow
                y = 60f
                paint.color = android.graphics.Color.BLACK
                paint.textSize = 22f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(name.uppercase(), 210f, y, paint)
                y += 35f

                val rightSections = listOfNotNull(
                    if (objective.isNotEmpty()) "PROFILE BRIEF" to objective else null,
                    if (experience.isNotEmpty()) "PROFESSIONAL HISTORY" to experience else null,
                    if (projects.isNotEmpty()) "KEY PROJECTS" to projects else null,
                    if (certificates.isNotEmpty()) "CERTIFICATES" to certificates else null,
                    if (achievements.isNotEmpty()) "ACHIEVEMENTS" to achievements else null
                )
                for ((title, body) in rightSections) {
                    paint.textSize = 12f
                    paint.color = accentColor
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(title, 210f, y, paint)
                    y += 18f

                    paint.textSize = 10f
                    paint.color = android.graphics.Color.DKGRAY
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        canvas.drawText(line, 210f, y, paint)
                        y += 16f
                    }
                    y += 12f
                }
            }

            3 -> { // Minimalist Centered PDF Engine
                paint.color = android.graphics.Color.BLACK
                paint.textSize = 24f
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(name.uppercase(), 595f / 2, y, paint)

                y += 20f
                paint.textSize = 9f
                paint.color = android.graphics.Color.GRAY
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("$email  |  $phone  |  $location", 595f / 2, y, paint)
                if(linkedin.isNotEmpty() || github.isNotEmpty()) {
                    y += 14f
                    canvas.drawText("$linkedin  |  $github", 595f / 2, y, paint)
                }

                y += 12f
                paint.color = accentColor
                canvas.drawLine((595f/2) - 60f, y, (595f/2) + 60f, y, paint)

                paint.textAlign = Paint.Align.LEFT
                y += 30f
                val fullSections = listOfNotNull(
                    if (objective.isNotEmpty()) "SUMMARY STRATEGY" to objective else null,
                    if (experience.isNotEmpty()) "EXPERIENCE PROFILE" to experience else null,
                    if (skills.isNotEmpty()) "TECHNICAL STACK" to skills else null,
                    if (education.isNotEmpty()) "ACADEMIC TIMELINE" to education else null,
                    if (projects.isNotEmpty()) "PROJECT PORTFOLIO" to projects else null,
                    if (certificates.isNotEmpty()) "CREDENTIALS & CERTIFICATES" to certificates else null,
                    if (achievements.isNotEmpty()) "HONORS & ACHIEVEMENTS" to achievements else null,
                    if (languages.isNotEmpty()) "LANGUAGES" to languages else null,
                    if (hobbies.isNotEmpty()) "HOBBIES" to hobbies else null
                )
                for ((title, body) in fullSections) {
                    paint.textSize = 12f
                    paint.color = accentColor
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(title, leftMargin, y, paint)
                    y += 18f

                    paint.textSize = 10f
                    paint.color = android.graphics.Color.BLACK
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        canvas.drawText(line, leftMargin, y, paint)
                        y += 16f
                    }
                    y += 14f
                }
            }

            4 -> { // Grid Block Config PDF Engine
                paint.color = android.graphics.Color.parseColor("#0F172A")
                canvas.drawRect(leftMargin, y - 20f, rightMargin, y + 25f, paint)
                paint.color = android.graphics.Color.WHITE
                paint.textSize = 18f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(name.uppercase(), leftMargin + 15f, y + 10f, paint)
                y += 50f

                if(objective.isNotEmpty()) {
                    paint.textSize = 11f
                    paint.color = accentColor
                    canvas.drawText("SUMMARY", leftMargin, y, paint)
                    y += 16f
                    paint.textSize = 10f
                    paint.color = android.graphics.Color.BLACK
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    objective.split("\n").forEach { line ->
                        canvas.drawText(line, leftMargin, y, paint)
                        y += 15f
                    }
                    y += 10f
                }

                val colWidth = 230f
                val rightColStart = leftMargin + colWidth + 20f

                // Parallel Dual Grid Drawing Mechanics
                var leftY = y
                var rightY = y

                // Left Column Items
                val leftGrid = listOfNotNull(
                    if (skills.isNotEmpty()) "ENGINEERING STACK" to skills else null,
                    if (experience.isNotEmpty()) "TIMELINE PATHWAY" to experience else null,
                    if (certificates.isNotEmpty()) "CERTIFICATES" to certificates else null,
                    if (languages.isNotEmpty()) "LANGUAGES" to languages else null
                )
                // Right Column Items
                val rightGrid = listOfNotNull(
                    if (projects.isNotEmpty()) "PROJECT HUB" to projects else null,
                    if (education.isNotEmpty()) "ACADEMICS" to education else null,
                    if (achievements.isNotEmpty()) "ACHIEVEMENTS" to achievements else null,
                    if (hobbies.isNotEmpty()) "HOBBIES" to hobbies else null
                )

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                for ((title, body) in leftGrid) {
                    paint.textSize = 11f
                    paint.color = accentColor
                    canvas.drawText(title, leftMargin, leftY, paint)
                    leftY += 16f
                    paint.textSize = 9f
                    paint.color = android.graphics.Color.BLACK
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        canvas.drawText(line, leftMargin, leftY, paint)
                        leftY += 14f
                    }
                    leftY += 12f
                }

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                for ((title, body) in rightGrid) {
                    paint.textSize = 11f
                    paint.color = accentColor
                    canvas.drawText(title, rightColStart, rightY, paint)
                    rightY += 16f
                    paint.textSize = 9f
                    paint.color = android.graphics.Color.BLACK
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        canvas.drawText(line, rightColStart, rightY, paint)
                        rightY += 14f
                    }
                    rightY += 12f
                }
            }

            else -> { // Standard Sequential Linear Base Format Engine
                paint.color = android.graphics.Color.BLACK
                paint.textSize = 22f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(name.uppercase(), leftMargin, y, paint)

                y += 20f
                paint.textSize = 10f
                paint.color = android.graphics.Color.DKGRAY
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText("$email • $phone • $location", leftMargin, y, paint)

                if(linkedin.isNotEmpty() || github.isNotEmpty()) {
                    y += 15f
                    canvas.drawText("${if(linkedin.isNotEmpty()) "LI: $linkedin " else ""}${if(github.isNotEmpty()) "| GH: $github" else ""}", leftMargin, y, paint)
                }

                y += 12f
                paint.color = android.graphics.Color.LTGRAY
                canvas.drawLine(leftMargin, y, rightMargin, y, paint)

                y += 25f
                val sequentialSections = listOfNotNull(
                    if (objective.isNotEmpty()) "CAREER OBJECTIVE" to objective else null,
                    if (experience.isNotEmpty()) "WORK EXPERIENCE" to experience else null,
                    if (skills.isNotEmpty()) "TECHNICAL SKILLS" to skills else null,
                    if (education.isNotEmpty()) "EDUCATION BACKGROUND" to education else null,
                    if (projects.isNotEmpty()) "PERSONAL PROJECTS" to projects else null,
                    if (certificates.isNotEmpty()) "CERTIFICATES" to certificates else null,
                    if (achievements.isNotEmpty()) "ACHIEVEMENTS" to achievements else null,
                    if (languages.isNotEmpty()) "LANGUAGES KNOWN" to languages else null,
                    if (hobbies.isNotEmpty()) "HOBBIES" to hobbies else null
                )

                for ((title, body) in sequentialSections) {
                    if (y > 1040f) break
                    paint.textSize = 12f
                    paint.color = accentColor
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(title, leftMargin, y, paint)
                    y += 18f

                    paint.textSize = 10f
                    paint.color = android.graphics.Color.BLACK
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    body.split("\n").forEach { line ->
                        if (y <= 1060f) {
                            canvas.drawText(line, leftMargin + 8f, y, paint)
                            y += 16f
                        }
                    }
                    y += 12f
                }
            }
        }

        pdf.finishPage(page)

        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloads, "Flagship_Resume_${System.currentTimeMillis()}.pdf")

        try {
            pdf.writeTo(FileOutputStream(file))
            Toast.makeText(this, "PDF Export Completed Successfully!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error Writing PDF: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            pdf.close()
        }
    }
}