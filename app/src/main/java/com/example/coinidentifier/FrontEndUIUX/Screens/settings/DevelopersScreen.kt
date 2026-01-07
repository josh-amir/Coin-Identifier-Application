package com.example.coinidentifier.FrontEndUIUX.Screens.settings

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.R

@Composable
fun DevelopersScreen(onNavigateBack: () -> Unit = {}) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Back Button Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onSurface
                    )
                }
                Text(
                    "Development Team",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
        // Enhanced Header Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = cs.surface
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                cs.primary.copy(alpha = 0.15f),
                                cs.secondary.copy(alpha = 0.1f),
                                cs.tertiary.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Group,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Meet The Team",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cs.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "The minds behind Sinsilyo",
                        fontSize = 15.sp,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoChip("5", "Developers", cs)
                        InfoChip("3", "Teams", cs)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- GROUP 1: FRONT END & PROJECT MANAGEMENT ---
        TeamSectionHeader("Front End Engineering & Project Management", Icons.Filled.Code, cs)

        DeveloperCard(
            name = "Prince Joshua Ngojo",
            role = "Project Manager & Lead Front End Engineer",
            bio = "Oversees project timelines, resource allocation, and team coordination. Leads front-end development architecture and successfully integrated the AI Chat Assistant for enhanced user support.",
            imageRes = R.drawable.prince,
            expertise = listOf("Project Management", "Frontend Architecture", "AI Integration", "UI/UX Design")
        )

        DeveloperCard(
            name = "Shayne Noelle Bangcailan",
            role = "UI/UX Developer & Research Specialist",
            bio = "Co-leads front-end development with a focus on user interface excellence. Conducts comprehensive research on design patterns, user experience best practices, and emerging technologies to ensure optimal application usability.",
            imageRes = R.drawable.shayne,
            expertise = listOf("UI/UX Design", "Design Research", "Frontend Development", "User Testing")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- GROUP 2: BACKEND & MACHINE LEARNING ---
        TeamSectionHeader("Backend Development & Machine Learning", Icons.Filled.DataObject, cs)

        DeveloperCard(
            name = "Mer Andreas Jorgio",
            role = "Backend Developer & ML Training Lead",
            bio = "Architects and implements robust backend infrastructure and server-side logic. Leads machine learning model development, training pipelines, and optimization for accurate coin identification and classification.",
            imageRes = R.drawable.mer,
            expertise = listOf("Backend Development", "ML Model Training", "System Architecture", "API Development")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- GROUP 3: CONTENT RESEARCH & QUALITY ASSURANCE ---
        TeamSectionHeader("Content Research & Quality Assurance", Icons.Filled.School, cs)

        DeveloperCard(
            name = "Juliana Eltagonde",
            role = "Content Research Lead & ML Training Specialist",
            bio = "Leads comprehensive research and curation of educational content, ensuring accuracy and relevance. Supports machine learning training through data validation and provides critical quality assurance testing across application features.",
            imageRes = R.drawable.juliana,
            expertise = listOf("Content Research", "Educational Design", "ML Data Support", "QA Testing")
        )

        DeveloperCard(
            name = "Daisy Mae Lascuña",
            role = "Content Researcher & QA Testing Specialist",
            bio = "Conducts in-depth research for educational content development and maintains information accuracy. Supports machine learning training initiatives and performs comprehensive quality assurance testing to ensure application reliability and user satisfaction.",
            imageRes = R.drawable.daisy,
            expertise = listOf("Content Research", "ML Training Support", "Quality Assurance", "Testing & Validation")
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Team Achievement Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = cs.primaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "Built with dedication",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Text(
                        "BSCS-3 Application Development and Emerging Technologies 2025",
                        fontSize = 13.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun InfoChip(value: String, label: String, cs: ColorScheme) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = cs.secondaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cs.onSecondaryContainer
            )
            Text(
                label,
                fontSize = 11.sp,
                color = cs.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun TeamSectionHeader(title: String, icon: ImageVector, cs: ColorScheme) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = cs.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun DeveloperCard(
    name: String,
    role: String,
    bio: String,
    imageRes: Int,
    expertise: List<String>
) {
    val cs = MaterialTheme.colorScheme
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Photo with gradient border
                Box {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .border(3.dp, cs.primary, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        color = cs.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = role,
                            color = cs.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Icon(
                    if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = cs.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = bio,
                        color = cs.onSurfaceVariant,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Expertise Tags
                    Text(
                        "Expertise:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        expertise.forEach { skill ->
                            ExpertiseChip(skill, cs)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpertiseChip(text: String, cs: ColorScheme) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = cs.secondaryContainer.copy(alpha = 0.5f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = cs.onSecondaryContainer
        )
    }
}
