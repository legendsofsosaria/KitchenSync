package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeCollection(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onCreateClick: () -> Unit = {}
) {

    // Temporary form data for UI prototype
    var collectionName by rememberSaveable {
        mutableStateOf("")
    }

    var collectionTag by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        CenterAlignedTopAppBar(
            title = {
                Text("Create Collection")
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            Text(
                text = "Collection Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = {
                            collectionName = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Collection Name")
                        },
                        placeholder = {
                            Text("Example: Quick Meals")
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(
                        value = collectionTag,
                        onValueChange = {
                            collectionTag = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Collection Tag")
                        },
                        placeholder = {
                            Text("Example: Under 30 min")
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "Recipes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedButton(
                onClick = {
                    // TODO: Connect to recipe selection screen
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Recipes")
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = onCreateClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Collection")
            }
        }
    }
}

// Android Studio preview
@Preview(showBackground = true)
@Composable
fun CreateRecipeCollectionPreview() {
    KitchenSyncTheme {
        CreateRecipeCollection(
            modifier = Modifier
        )
    }
}