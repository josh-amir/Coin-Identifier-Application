package com.example.coinidentifier.FrontEndUIUX.Screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinDarkOlive
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinGold
import com.example.coinidentifier.FrontEndUIUX.Theme.CoinSurface
import com.example.coinidentifier.FrontEndUIUX.Screens.home.SubtitleStyle
import com.example.coinidentifier.FrontEndUIUX.Screens.home.TitleStyle
import com.example.coinidentifier.R

@Composable
fun DevelopersScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoinDarkOlive)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // PAGE HEADER
        Text("The Team", style = TitleStyle.copy(color = Color.White), modifier = Modifier.padding(bottom = 8.dp))
        Text("Meet the minds behind Barya", style = SubtitleStyle, modifier = Modifier.padding(bottom = 24.dp))

        // --- GROUP 1: FRONT END ---
        TeamSectionHeader("Front End Engineering", Icons.Filled.Code)

        DeveloperCard(
            name = "Prince Joshua Ngojo",
            role = "Lead Front End Engineer",
            // "Orchestrated visual data acquisition" implies leadership
            bio = "Spearheads the architecture, design systems, and user experience. Leads technical implementation and orchestrated the visual data acquisition for model training.",
            imageRes = R.drawable.prince
        )

        DeveloperCard(
            name = "Shayne Noelle Bangcailan",
            role = "UI/UX Developer",
            // "Curated the image dataset" fits well with a Designer role
            bio = "Bridges design and code to create intuitive interfaces. Ensures the app is functional and curated the image dataset for the machine learning model.",
            imageRes = R.drawable.shayne
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- GROUP 2: BACK END & ML ---
        TeamSectionHeader("Back End & AI", Icons.Filled.DataObject)

        DeveloperCard(
            name = "Mer Andreas Jorgio",
            role = "Backend Systems Engineer",
            bio = "Architects server-side logic and trains the Machine Learning models for precise coin identification.",
            imageRes = R.drawable.mer
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- GROUP 3: KNOWLEDGE ENGINEERING ---
        TeamSectionHeader("Knowledge Engineering", Icons.Filled.School)

        DeveloperCard(
            name = "Juliana Eltagonde",
            role = "Knowledge Engineering Lead",
            // "Compiled extensive image library" sounds academic and structured
            bio = "Curates and encodes historical coin data. Compiled the extensive image library used to train the AI's recognition capabilities.",
            imageRes = R.drawable.juliana
        )

        DeveloperCard(
            name = "Daisy Mae Lascuña",
            role = "Technical Research Specialist",
            // "Acquired diverse coin imagery" emphasizes the variety needed for research
            bio = "Conducts data verification and implements factual resources. Acquired diverse coin imagery to enhance the model's accuracy.",
            imageRes = R.drawable.daisy
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun TeamSectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
    ) {
        Icon(icon, null, tint = CoinGold, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, color = CoinGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun DeveloperCard(name: String, role: String, bio: String, imageRes: Int) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoinSurface),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // PHOTO SECTION
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .border(2.dp, CoinGold, CircleShape)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = role, color = CoinGold, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = bio, color = Color.LightGray, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}