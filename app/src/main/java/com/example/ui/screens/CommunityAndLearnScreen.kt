package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CampaignEntity
import com.example.data.local.PlasticLogEntity
import com.example.data.local.UserEntity
import com.example.data.model.AwarenessCatalog
import com.example.data.model.TransparencyTag
import com.example.data.model.WasteCatalog
import com.example.ui.components.PrototypeNoticeBanner
import com.example.ui.components.SectionHeaderBanner
import com.example.ui.components.SmartWasteCard
import com.example.ui.components.TransparencyBadge
import com.example.ui.theme.AccentCommunityGold
import com.example.ui.theme.AccentHomeEmerald
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityAndLearnScreen(
    initialTab: Int,
    currentUser: UserEntity?,
    allUsers: List<UserEntity>,
    campaigns: List<CampaignEntity>,
    completedChallengesCsv: String,
    quizBestScore: Int,
    plasticLogs: List<PlasticLogEntity>,
    onToggleCampaign: (CampaignEntity) -> Unit,
    onToggleChallenge: (String) -> Unit,
    onSaveQuizScore: (Int) -> Unit,
    onSavePlasticLog: (Int, Int, Double, String) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Community") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Learn & Quiz") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Wealth") })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Plastic") })
        }

        when (activeTab) {
            0 -> {
                // 6.13 Community & Green Rewards + 7.11 Cleanliness Drives
                val completedSet = completedChallengesCsv.split(",").filter { it.isNotBlank() }.toSet()
                val pts = currentUser?.greenPoints ?: 0
                val badges = buildList {
                    if (pts >= 20) add("Eco Starter")
                    if (pts >= 100) add("Cleanliness Guardian")
                    if (pts >= 250) add("Zero-Waste Champion")
                    if (quizBestScore >= 4) add("Segregation Scholar")
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Community & Cleanliness Drives",
                            subtitle = "Green Points • Badges • Weekly Challenges • Demo Citizens Leaderboard",
                            accentColor = AccentCommunityGold,
                            tag = TransparencyTag.LOCAL
                        )
                    }

                    item {
                        SmartWasteCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Your Green Points", style = MaterialTheme.typography.labelLarge)
                                    Text("$pts pts", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = AccentCommunityGold)
                                }
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AccentCommunityGold, modifier = Modifier.size(42.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Earned Badges: ${if (badges.isEmpty()) "Complete a report or challenge to unlock" else badges.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Weekly Citizen Challenges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            val challenges = listOf(
                                "ch_segregate" to "7-Day Wet & Dry Kitchen Segregation",
                                "ch_bag" to "Zero Single-Use Carry Bags This Week",
                                "ch_ewaste" to "Collect Old Batteries/Cables for Drop-Off"
                            )
                            challenges.forEach { (id, title) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = completedSet.contains(id), onCheckedChange = { onToggleChallenge(id) })
                                    Text(title, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    item {
                        Image(
                            painter = painterResource(id = R.drawable.img_community_drive),
                            contentDescription = "Navi Mumbai Cleanliness Drive",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(155.dp).clip(RoundedCornerShape(22.dp))
                        )
                    }

                    items(campaigns, key = { it.id }) { cmp ->
                        SmartWasteCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${cmp.locality} • ${cmp.dateLabel}", style = MaterialTheme.typography.labelMedium, color = AccentCommunityGold, fontWeight = FontWeight.Bold)
                                TransparencyBadge(TransparencyTag.LOCAL)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(cmp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(cmp.description, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Volunteers: ${cmp.volunteersCount} / ${cmp.targetVolunteers}", style = MaterialTheme.typography.labelLarge)
                                Button(
                                    onClick = { onToggleCampaign(cmp) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (cmp.userJoined) MaterialTheme.colorScheme.secondary else AccentCommunityGold)
                                ) {
                                    Icon(Icons.Default.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(if (cmp.userJoined) "Joined ✓" else "Join (+30 pts)")
                                }
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Text("Civic Leaderboard (DEMO Citizens)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            allUsers.take(6).forEachIndexed { idx, u ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("#${idx + 1} ${u.name} (${u.homeLocality})", style = MaterialTheme.typography.bodyMedium)
                                    Text("${u.greenPoints} pts", fontWeight = FontWeight.Bold, color = AccentCommunityGold)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // 6.14 Learn & Awareness Centre (10 Modules + 5-Question Quiz)
                val answers = remember { mutableStateMapOf<Int, Int>() }
                var submittedScore by remember { mutableStateOf<Int?>(null) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Learn & Awareness Centre",
                            subtitle = "10 educational modules • 5-question quiz (Best Score: $quizBestScore / 5)",
                            accentColor = AccentCommunityGold,
                            tag = TransparencyTag.LOCAL
                        )
                    }

                    items(AwarenessCatalog.modules, key = { it.id }) { mod ->
                        SmartWasteCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = AccentCommunityGold)
                                Text("${mod.id}. ${mod.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("${mod.readTimeMin} min", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(mod.summary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            mod.keyPoints.forEach { pt ->
                                Text("• $pt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        SmartWasteCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Quiz, contentDescription = null, tint = AccentCommunityGold)
                                Text("5-Question Sustainability Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            AwarenessCatalog.quizQuestions.forEach { q ->
                                Text("${q.id}. ${q.question}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                q.options.forEachIndexed { idx, opt ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = answers[q.id] == idx, onClick = { answers[q.id] = idx })
                                        Text(opt, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (submittedScore != null) {
                                    Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.labelSmall, color = AccentHomeEmerald)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Button(
                                onClick = {
                                    val score = AwarenessCatalog.quizQuestions.count { answers[it.id] == it.correctIndex }
                                    submittedScore = score
                                    onSaveQuizScore(score)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCommunityGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Submit Quiz")
                            }
                            if (submittedScore != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Your Score: $submittedScore / 5 (Best: ${maxOf(quizBestScore, submittedScore!!)} / 5)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            2 -> {
                // 6.11 Waste-to-Wealth Calculator
                var selectedCat by remember { mutableStateOf("Plastic") }
                var catOpen by remember { mutableStateOf(false) }
                var weightKgInput by remember { mutableStateOf("10") }
                val kg = weightKgInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val info = WasteCatalog.infoFor(selectedCat)
                val recoverableKg = kg * (info.recoverablePercent / 100.0)
                val valueInr = kg * info.rupeePerKg
                val co2Avoided = kg * info.co2SavedPerKg

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Waste-to-Wealth Calculator",
                            subtitle = "Estimate recoverable value (₹), CO₂ avoided & reuse pathways (Planning Estimates)",
                            accentColor = AccentHomeEmerald,
                            tag = TransparencyTag.LOCAL
                        )
                    }
                    item {
                        SmartWasteCard {
                            ExposedDropdownMenuBox(expanded = catOpen, onExpandedChange = { catOpen = !catOpen }) {
                                OutlinedTextField(
                                    value = selectedCat,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Waste Category") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catOpen) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = catOpen, onDismissRequest = { catOpen = false }) {
                                    WasteCatalog.categoryNames.forEach { cat ->
                                        DropdownMenuItem(text = { Text(cat) }, onClick = { selectedCat = cat; catOpen = false })
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = weightKgInput,
                                onValueChange = { weightKgInput = it },
                                label = { Text("Quantity (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Planning Estimates (Indicative)", style = MaterialTheme.typography.labelLarge, color = AccentHomeEmerald, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Recoverable Material: ${String.format(Locale.ENGLISH, "%.1f", recoverableKg)} kg (${info.recoverablePercent}%)")
                            Text("• Indicative Value: ₹${String.format(Locale.ENGLISH, "%.0f", valueInr)}")
                            Text("• CO₂ Emissions Avoided: ${String.format(Locale.ENGLISH, "%.2f", co2Avoided)} kg CO₂e")
                            Text("• Recycling Route: ${info.recyclingPossibility}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Reuse Suggestions:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                            info.reuseSuggestions.forEach { s -> Text("• $s", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    item {
                        PrototypeNoticeBanner("All monetary rates (₹/kg) and CO₂ factors are educational planning estimates and vary with local scrap quality and market rates.")
                    }
                }
            }

            else -> {
                // 7.12 Plastic Footprint Calculator
                var bottlesPerDay by remember { mutableStateOf("1") }
                var bagsPerDay by remember { mutableStateOf("2") }
                var wrappersPerDay by remember { mutableStateOf("3") }
                var takeawayPerWeek by remember { mutableStateOf("2") }

                val b = bottlesPerDay.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val bg = bagsPerDay.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val w = wrappersPerDay.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val t = takeawayPerWeek.toIntOrNull()?.coerceAtLeast(0) ?: 0

                val dailyItems = b + bg + w + (t / 7)
                val dailyGrams = (b * 22) + (bg * 8) + (w * 5) + ((t * 35) / 7)
                val weeklyGrams = dailyGrams * 7
                val monthlyKg = (dailyGrams * 30) / 1000.0

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeaderBanner(
                            title = "Plastic Footprint Calculator",
                            subtitle = "Daily, weekly & monthly single-use plastic estimate + reusable swaps",
                            accentColor = AccentHomeEmerald,
                            tag = TransparencyTag.LOCAL
                        )
                    }
                    item {
                        SmartWasteCard {
                            OutlinedTextField(bottlesPerDay, { bottlesPerDay = it }, label = { Text("PET Bottles / day (~22g each)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(bagsPerDay, { bagsPerDay = it }, label = { Text("Carry Bags / day (~8g each)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(wrappersPerDay, { wrappersPerDay = it }, label = { Text("Snack / Sachet Wrappers / day (~5g each)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(takeawayPerWeek, { takeawayPerWeek = it }, label = { Text("Food Takeaway Containers / week (~35g each)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(12.dp))
                            Text("Estimated Consumption (Planning Estimate):", fontWeight = FontWeight.Bold, color = AccentHomeEmerald)
                            Text("• Daily: $dailyGrams g (~$dailyItems items)")
                            Text("• Weekly: $weeklyGrams g (${String.format(Locale.ENGLISH, "%.2f", weeklyGrams / 1000.0)} kg)")
                            Text("• Monthly: ${String.format(Locale.ENGLISH, "%.2f", monthlyKg)} kg")
                            Spacer(Modifier.height(8.dp))
                            Text("Recommended Swaps:", fontWeight = FontWeight.SemiBold)
                            Text("• Carry a folding cotton bag & stainless-steel bottle.\n• Choose 'No cutlery' on food delivery orders.\n• Buy family-size refill pouches instead of small sachets.", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onSavePlasticLog(dailyItems, dailyGrams, monthlyKg, "Reusable Cloth Bag & Steel Bottle") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Snapshot Locally (${plasticLogs.size} saved)")
                            }
                        }
                    }
                }
            }
        }
    }
}
