package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(
    modifier: Modifier,
    onNutritionClick: () -> Unit,
    onMealPlanClick: () -> Unit)

{
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        color = MaterialTheme.colorScheme.background,
    ) {
        // Column for dashboard content
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row {
                Text(
                    "Kitchen",
                    style=MaterialTheme.typography.headlineMedium,
                    fontWeight= FontWeight.Bold,
                )
                Text(
                    "Sync",
                    style=MaterialTheme.typography.headlineMedium,
                    fontWeight= FontWeight.Bold,
                    color=Color(0xFFFF9ECD)
                )
            }

            Text("Welcome back, User!",
                modifier = Modifier.padding(top=16.dp),
                fontWeight= FontWeight.Bold,
                style=MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
            ){
                Text("Today's Overview",
                    style=MaterialTheme.typography.bodyMedium,
                    color=Color.Gray
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "See more >",
                    modifier = Modifier.clickable {
                        onNutritionClick()
                    },
                    style=MaterialTheme.typography.bodyMedium,
                    color=Color(0xFFFF9ECD),
                )


            }


            // Row 1 - 'Calories' card, 'Protein' card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f).height(150.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface

                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier.padding(12.dp)
                        ){
                            Text(
                                "Calories",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight= FontWeight.Bold,
                                )

                            Text(
                                "1750",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "/ 2000 kcal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )

                            LinearProgressIndicator(
                                progress = { 0.88f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = Color(0xFFFF9ECD),
                                trackColor = Color(0xFFFFD6EA),
                                drawStopIndicator = {}
                            )

                        }
                    }
                }
                Card(
                    modifier = Modifier.weight(1f).height(150.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface

                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier.padding(12.dp)
                        ){
                            Text(
                                "Protein",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight= FontWeight.Bold,
                            )

                            Text(
                                "120 g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "/ 150 g",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )

                            LinearProgressIndicator(
                                progress = { 0.8f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = Color(0xFFA0DEA3),
                                trackColor = Color(0xFFD6F1D7),
                                drawStopIndicator = {}
                            )

                        }
                    }
                }
            }

            // Row 2 - 'Carbs' card, 'Fats' card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f).height(150.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface

                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier.padding(12.dp)
                        ){
                            Text(
                                "Carbs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight= FontWeight.Bold,
                            )

                            Text(
                                "180 g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "/ 250 g",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )

                            LinearProgressIndicator(
                                progress = { 0.72f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = Color(0xFFFFD488),
                                trackColor = Color(0xFFFFECCC),
                                drawStopIndicator = {}
                            )

                        }
                    }

                }
                Card(
                    modifier = Modifier.weight(1f).height(150.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface

                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier.padding(12.dp)
                        ) {
                            Text(
                                "Fats",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )

                            Text(
                                "55 g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "/ 70 g",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )

                            LinearProgressIndicator(
                                progress = { 0.79f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = Color(0xFFBD8BD8),
                                trackColor = Color(0xFFE3CDEE),
                                drawStopIndicator = {}
                            )

                        }
                    }
                }
            }

            // ---------- "Today's Meals" section ----------

            // Section header + "view all" link

            Row(
                modifier = Modifier.fillMaxWidth(),
            ){
                Text(
                    "Today's Meals",
                    style=MaterialTheme.typography.headlineMedium,
                    fontWeight= FontWeight.Bold,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "View All",
                    modifier = Modifier.clickable {
                        onMealPlanClick()
                    },
                    color=Color(0xFFFF9ECD),
                )
            }


            // Breakfast card
            Card (
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
                )
            ){
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Breakfast",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Lunch card
            Card (
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface

                )
            ){
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Lunch",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Dinner card
            Card (
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface

                )
            ){
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Dinner",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Snacks card
            Card (
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface

                )
            ){
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Snacks",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }


        }
    }





}