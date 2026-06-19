package com.example.resumebuilder

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class HomeActivity : ComponentActivity() {

    lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DBHelper(this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00E5FF),
                    secondary = Color(0xFF00E676),
                    background = Color(0xFF0B121F),
                    surface = Color(0xFF1E293B),
                )
            ) {
                HomeScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun HomeScreen() {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        var search by remember { mutableStateOf("") }
        var selectedColorFilter by remember { mutableStateOf("All") }
        var showLoginDialog by remember { mutableStateOf(false) }
        var showProfileMenu by remember { mutableStateOf(false) }
        var showExitDialog by remember { mutableStateOf(false) }

        var sessionUpdateTrigger by remember { mutableStateOf(0) }

        val isLogin = remember(sessionUpdateTrigger) { db.checkLogin() }
        val userName = remember(sessionUpdateTrigger) { if (isLogin) db.getUserName() else "Guest User" }

        val colorFilters = listOf("All", "Cyan", "Emerald", "Royal Blue", "Crimson", "Amber")

        val templates = listOf(
            VisualTemplateItem("Modern Corporate", "Recommended", "JERRY", hasHeaderBlock = true, hasCircularAvatar = false, hasAccentColor = true, layoutType = 1),
            VisualTemplateItem("Creative Designer", "Trending", "JERRY", hasHeaderBlock = false, hasCircularAvatar = true, hasAccentColor = true, layoutType = 2),
            VisualTemplateItem("Minimalist Executive", "Clean Style", "JERRY", hasHeaderBlock = false, hasCircularAvatar = false, hasAccentColor = false, layoutType = 3),
            VisualTemplateItem("Technical Developer", "Tech Stack Optimized", "JERRY", hasHeaderBlock = true, hasCircularAvatar = true, hasAccentColor = true, layoutType = 4),
            VisualTemplateItem("ATS High Success", "HR Passed", "JERRY", hasHeaderBlock = false, hasCircularAvatar = false, hasAccentColor = false, layoutType = 1),
            VisualTemplateItem("Premium Executive", "Elite Tier", "JERRY", hasHeaderBlock = true, hasCircularAvatar = false, hasAccentColor = true, layoutType = 2),
            VisualTemplateItem("Silicon Valley Tech", "Hot", "JERRY", hasHeaderBlock = false, hasCircularAvatar = true, hasAccentColor = false, layoutType = 4),
            VisualTemplateItem("Vibrant Portfolio", "Stylish", "JERRY", hasHeaderBlock = true, hasCircularAvatar = true, hasAccentColor = true, layoutType = 3),
            VisualTemplateItem("Classic Editorial", "Standard", "JERRY", hasHeaderBlock = false, hasCircularAvatar = false, hasAccentColor = false, layoutType = 1),
            VisualTemplateItem("MBA Management", "Corporate", "JERRY", hasHeaderBlock = true, hasCircularAvatar = false, hasAccentColor = true, layoutType = 2)
        )

        val CyberGradient = Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
        val BackgroundGradient = Brush.verticalGradient(colors = listOf(Color(0xFF070B19), Color(0xFF0F2027)))

        BackHandler(enabled = true) {
            if (drawerState.isOpen) {
                scope.launch { drawerState.close() }
            } else {
                showExitDialog = true
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Color(0xFF0F172A),
                    modifier = Modifier.width(310.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(CyberGradient, RoundedCornerShape(24.dp))
                            .padding(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountCircle, null, tint = Color.White, modifier = Modifier.size(36.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = "Welcome back,", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                Text(text = userName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    NavigationDrawerItem(
                        label = { Text("Home Dashboard", fontWeight = FontWeight.SemiBold) },
                        selected = true,
                        icon = { Icon(Icons.Default.Home, null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.15f),
                            selectedIconColor = Color(0xFF00E5FF),
                            selectedTextColor = Color(0xFF00E5FF)
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        onClick = { scope.launch { drawerState.close() } }
                    )

                    if (isLogin) {
//                        NavigationDrawerItem(
//                            label = { Text("My Resumes", fontWeight = FontWeight.Medium) },
//                            selected = false,
//                            icon = { Icon(Icons.Default.Favorite, null, tint = Color.White.copy(alpha = 0.7f)) },
//                            colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
//                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
//                            onClick = {
//                                scope.launch { drawerState.close() }
//                                startActivity(Intent(this@HomeActivity, SavedResumesActivity::class.java))
//                            }
//                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp, horizontal = 24.dp), color = Color.White.copy(alpha = 0.1f))

                        NavigationDrawerItem(
                            label = { Text("Logout Account", color = Color(0xFFFF5252)) },
                            selected = false,
                            icon = { Icon(Icons.Default.ExitToApp, null, tint = Color(0xFFFF5252)) },
                            colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
                            modifier = Modifier.padding(horizontal = 12.dp),
                            onClick = {
                                db.logout()
                                sessionUpdateTrigger++
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "FLAGSHIP LAYOUTS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp,
                                    brush = CyberGradient
                                )
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, null, tint = Color(0xFF00E5FF))
                            }
                        },
                        actions = {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .background(
                                            if (isLogin) Color(0xFF00E676).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                                            CircleShape
                                        )
                                        .border(1.dp, if (isLogin) Color(0xFF00E676) else Color.Transparent, CircleShape)
                                ) {
                                    IconButton(onClick = { showProfileMenu = true }) {
                                        Icon(
                                            Icons.Default.AccountCircle,
                                            contentDescription = null,
                                            tint = if (isLogin) Color(0xFF00E676) else Color.White
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showProfileMenu,
                                    onDismissRequest = { showProfileMenu = false },
                                    modifier = Modifier.background(Color(0xFF1E293B)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Manage Profile", color = Color.White) },
                                        leadingIcon = { Icon(Icons.Default.Person, null, tint = Color(0xFF00E5FF)) },
                                        onClick = { showProfileMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("App Settings", color = Color.White) },
                                        leadingIcon = { Icon(Icons.Default.Settings, null, tint = Color(0xFF00E5FF)) },
                                        onClick = { showProfileMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Help & Feedback", color = Color.White) },
                                        leadingIcon = { Icon(Icons.Default.Info, null, tint = Color(0xFF00E5FF)) },
                                        onClick = { showProfileMenu = false }
                                    )
                                    if (!isLogin) {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                        DropdownMenuItem(
                                            text = { Text("Sign In", color = Color(0xFF00E676)) },
                                            leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF00E676)) },
                                            onClick = {
                                                showProfileMenu = false
                                                startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                                            }
                                        )
                                    }
                                }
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
                    Box(modifier = Modifier.size(200.dp).offset((-50).dp, 40.dp).blur(80.dp).background(Color(0xFF00E5FF).copy(alpha = 0.15f), CircleShape))
                    Box(modifier = Modifier.size(250.dp).align(Alignment.BottomEnd).offset(80.dp, 80.dp).blur(100.dp).background(Color(0xFF00E676).copy(alpha = 0.15f), CircleShape))

                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 8.dp)
                                .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(20.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
                            placeholder = { Text("Search 10+ flagship layouts...", color = Color.Gray) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF00E5FF)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            singleLine = true
                        )

                        Text(
                            text = "FILTER BY PALETTE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            items(colorFilters) { filter ->
                                val isSelected = selectedColorFilter == filter
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedColorFilter = filter }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(text = filter, color = if (isSelected) Color(0xFF00E5FF) else Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            contentPadding = PaddingValues(bottom = 40.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                templates.filter { it.name.contains(search, true) }
                            ) { item ->
                                WhitePaperTemplateShowcase(
                                    item = item,
                                    onClick = {
                                        if (!isLogin) {
                                            showLoginDialog = true
                                        } else {
                                            val intent = Intent(this@HomeActivity, TemplateActivity::class.java)
                                            intent.putExtra("template", item.name)
                                            startActivity(intent)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                containerColor = Color(0xFF111C2E),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color(0xFFFF5252))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Exit Application?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                text = {
                    Text("Are you sure you want to close the builder? Unsaved progress on empty fields may be cleared.", color = Color.LightGray, fontSize = 14.sp)
                },
                confirmButton = {
                    Button(
                        onClick = { finish() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Exit Now", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("Stay Here", color = Color(0xFF00E5FF), fontWeight = FontWeight.Medium)
                    }
                }
            )
        }

        if (showLoginDialog) {
            AlertDialog(
                onDismissRequest = { showLoginDialog = false },
                containerColor = Color(0xFF111C2E),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp)),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Authentication Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
                text = {
                    Text("Unlock access to flagship premium layouts and cloud-saving integrations instantly.", color = Color.LightGray, fontSize = 14.sp)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLoginDialog = false
                            startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .background(CyberGradient, RoundedCornerShape(50.dp))
                            .clip(RoundedCornerShape(50.dp)),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text("Sign In Safely", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLoginDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }

    @Composable
    fun WhitePaperTemplateShowcase(item: VisualTemplateItem, onClick: () -> Unit) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.98f else 1f,
            animationSpec = tween(durationMillis = 100),
            label = "paperScale"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.name, color = Color.White, modifier = Modifier.padding(start = 2.dp), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Box(
                    modifier = Modifier
                        .background(Color(0xFF00E676).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .border(0.5.dp, Color(0xFF00E676).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(item.tag, color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                // Procedural view setup mapping all 5 modules across the layout architectures
                Box(modifier = Modifier.fillMaxSize().padding(bottom = 44.dp)) {
                    when (item.layoutType) {
                        2 -> SideBarLayoutPreview(item)
                        3 -> MinimalistLayoutPreview(item)
                        4 -> GridBlockLayoutPreview(item)
                        else -> StandardLinearLayoutPreview(item)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(34.dp)
                            .align(Alignment.Center)
                            .background(Color(0xFF2563EB), RoundedCornerShape(50.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Choose template",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // --- VARIANT LAYOUT 1: STANDARD LINEAR STRUCTURAL LAYOUT (ALL FIELDS SHOWING) ---
    @Composable
    fun StandardLinearLayoutPreview(item: VisualTemplateItem) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (item.hasHeaderBlock) {
                    Box(modifier = Modifier.size(24.dp).background(Color(0xFF1E293B), RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                        Text("DA", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(item.mockName, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    Text("New Delhi, India • info@domain.com", color = Color.Gray, fontSize = 6.sp)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.LightGray.copy(alpha = 0.4f))

            // All modules loaded systematically
            DummyContentBlock("SUMMARY", item.hasAccentColor, 12.dp)
            DummyContentBlock("PROFESSIONAL EXPERIENCE", item.hasAccentColor, 20.dp)
            DummyContentBlock("SKILLS", item.hasAccentColor, 10.dp)
            DummyContentBlock("EDUCATION", item.hasAccentColor, 10.dp)
            DummyContentBlock("CERTIFICATES & ACHIEVEMENTS", item.hasAccentColor, 10.dp)
        }
    }

    // --- VARIANT LAYOUT 2: ASYMMETRIC SIDEBAR LAYOUT (ALL FIELDS SHOWING) ---
    @Composable
    fun SideBarLayoutPreview(item: VisualTemplateItem) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Sidebar Section (Personal, Skills, Education)
            Column(modifier = Modifier.weight(0.35f).fillMaxHeight().background(Color(0xFFF8FAFC)).padding(4.dp)) {
                Box(modifier = Modifier.size(24.dp).background(Color.LightGray, CircleShape))
                Spacer(modifier = Modifier.height(6.dp))

                DummyContentBlock("SKILLS", item.hasAccentColor, 18.dp)
                Spacer(modifier = Modifier.height(4.dp))
                DummyContentBlock("EDUCATION", item.hasAccentColor, 18.dp)
            }
            Spacer(modifier = Modifier.width(6.dp))

            // Main Body Section (Personal Name, Summary, Experience, Certificates)
            Column(modifier = Modifier.weight(0.65f)) {
                Text(item.mockName, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Text("Senior Executive Profile", color = if(item.hasAccentColor) Color(0xFF00838F) else Color.Gray, fontSize = 7.sp)
                HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp), color = Color.LightGray.copy(alpha = 0.4f))

                DummyContentBlock("SUMMARY", item.hasAccentColor, 12.dp)
                DummyContentBlock("PROFESSIONAL EXPERIENCE", item.hasAccentColor, 22.dp)
                DummyContentBlock("CERTIFICATES & ACHIEVEMENTS", item.hasAccentColor, 12.dp)
            }
        }
    }

    // --- VARIANT LAYOUT 3: MINIMALIST ACCENT LAYOUT (ALL FIELDS SHOWING) ---
    @Composable
    fun MinimalistLayoutPreview(item: VisualTemplateItem) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(item.mockName, color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, letterSpacing = 1.sp)
            Text("Bengaluru, IN • portfolio.dev", color = Color.Gray, fontSize = 6.sp)
            Box(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth(0.3f).height(1.5.dp).background(Color(0xFF00838F)))

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                DummyContentBlock("SUMMARY", item.hasAccentColor, 10.dp)
                DummyContentBlock("PROFESSIONAL EXPERIENCE", item.hasAccentColor, 20.dp)
                DummyContentBlock("SKILLS", item.hasAccentColor, 10.dp)
                DummyContentBlock("EDUCATION", item.hasAccentColor, 10.dp)
                DummyContentBlock("CERTIFICATES & ACHIEVEMENTS", item.hasAccentColor, 10.dp)
            }
        }
    }

    // --- VARIANT LAYOUT 4: GRID BLOCK GRAPHIC LAYOUT (ALL FIELDS SHOWING) ---
    @Composable
    fun GridBlockLayoutPreview(item: VisualTemplateItem) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0F172A)).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(20.dp).background(Color.White, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text(item.mockName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))

            DummyContentBlock("SUMMARY", true, 12.dp)
            Spacer(modifier = Modifier.height(2.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.weight(1f)) {
                    DummyContentBlock("PROFESSIONAL EXPERIENCE", true, 22.dp)
                    DummyContentBlock("SKILLS", false, 12.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    DummyContentBlock("EDUCATION", false, 14.dp)
                    DummyContentBlock("CERTIFICATES", true, 20.dp)
                }
            }
        }
    }

    @Composable
    fun DummyContentBlock(title: String, useAccent: Boolean, height: androidx.compose.ui.unit.Dp) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(title, color = if (useAccent) Color(0xFF00838F) else Color.Black, fontSize = 6.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp).height(height).background(Color(0xFFF1F5F9), RoundedCornerShape(1.dp)))
    }

    data class VisualTemplateItem(
        val name: String,
        val tag: String,
        val mockName: String,
        val hasHeaderBlock: Boolean,
        val hasCircularAvatar: Boolean,
        val hasAccentColor: Boolean,
        val layoutType: Int
    )
}