package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import ca.gbc.comp3074.group88.kitchensync.utils.ImageStorage
import ca.gbc.comp3074.group88.kitchensync.viewmodelfactories.RecipeCollectionViewModelFactory
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeCollectionViewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeCollection(
    modifier: Modifier = Modifier,
    collectionID: Int? = null,
    onBackClick: () -> Unit = {},
    onCreateClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val viewModel: RecipeCollectionViewModel = viewModel(
        factory = RecipeCollectionViewModelFactory(
            database.recipeCollectionDao(),
            database.collectionRecipeDao()
        )
    )

    val existingCollection = collectionID?.let { id ->
        viewModel.getRecipeCollectionByID(id).collectAsState(initial = null).value
    }

    var collectionName by rememberSaveable { mutableStateOf("") }
    var collectionTag by rememberSaveable { mutableStateOf("") }
    var isInitialized by rememberSaveable(collectionID) { mutableStateOf(false) }

    // Image handling for collection creation/edit (preserves original image until replaced successfully)
    var imageURI by rememberSaveable(collectionID) {
        mutableStateOf<String?>(null)
    }
    var originalImageURI by rememberSaveable(collectionID) {
        mutableStateOf<String?>(null)
    }
    var isLoadingImage by remember {
        mutableStateOf(false)
    }
    var isSaving by remember {
        mutableStateOf(false)
    }
    var errorMessage by remember {
        mutableStateOf("")
    }
    var collectionSaved by remember {
        mutableStateOf(false)
    }
    val coroutineScope = rememberCoroutineScope()
    val latestImageURI by rememberUpdatedState(imageURI)
    val latestCollectionSaved by rememberUpdatedState(collectionSaved)

    LaunchedEffect(existingCollection) {
        if (existingCollection != null && !isInitialized) {
            collectionName = existingCollection.name
            collectionTag = existingCollection.tag
            imageURI = existingCollection.imageURI
            originalImageURI = existingCollection.imageURI
            isInitialized = true
        }
    }

    var showNameError by rememberSaveable { mutableStateOf(false) }

    val isEditing = collectionID != null && collectionID > 0

    // Opens android's photo picker and copies the selected image into the apps storage
    // keep the resulting local URI in imageURI
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { selectedUri ->
            coroutineScope.launch {
                isLoadingImage = true
                errorMessage = ""

                val savedImageURI = ImageStorage.saveImage(context, selectedUri)

                if (savedImageURI != null) {
                    // Delete a previously selected temporary image
                    if (
                        imageURI != originalImageURI &&
                        !imageURI.isNullOrBlank()
                    ) {
                        ImageStorage.deleteImage(context, imageURI)
                    }

                    imageURI = savedImageURI
                } else {
                    errorMessage = "Failed to save image. Please try again."
                }

                isLoadingImage = false
            }
        }
    }

    // Clean up temporary picked image if the user backs out without saving
    DisposableEffect(Unit) {
        onDispose {
            if (!latestCollectionSaved) {
                if (
                    latestImageURI != originalImageURI &&
                    !latestImageURI.isNullOrBlank()
                ) {
                    coroutineScope.launch {
                        ImageStorage.deleteImage(context, latestImageURI)
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(if (!isEditing) "Create Collection" else "Edit Collection")
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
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
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB85F83)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Collection image picker / preview
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clickable(enabled = !isLoadingImage) {
                                imagePicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (imageURI != null) {
                            AsyncImage(
                                model = imageURI,
                                contentDescription = "Collection Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Add Collection Image",
                                    tint = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = if (isLoadingImage) {
                                        "Loading image..."
                                    } else {
                                        "Add Collection Image"
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = {
                            collectionName = it
                            showNameError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Collection Name") },
                        placeholder = { Text("Example: Quick Meals") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        isError = showNameError,
                        supportingText = {
                            if (showNameError) {
                                Text("Please enter a collection name")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = collectionTag,
                        onValueChange = { collectionTag = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Collection Tag (optional)") },
                        placeholder = { Text("Example: Under 30 min") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    if (collectionName.isBlank()) {
                        showNameError = true
                    } else {
                        errorMessage = ""
                        isSaving = true

                        if (isEditing) {
                            viewModel.updateRecipeCollection(
                                collectionID = collectionID!!,
                                name = collectionName.trim(),
                                tag = collectionTag.trim(),
                                imageURI = imageURI,
                                onSuccess = {
                                    collectionSaved = true
                                    isSaving = false

                                    // Delete the previous image only after the update succeeds
                                    if (
                                        originalImageURI != imageURI &&
                                        !originalImageURI.isNullOrBlank()
                                    ) {
                                        coroutineScope.launch {
                                            ImageStorage.deleteImage(context, originalImageURI)
                                        }
                                    }

                                    onCreateClick()
                                },
                                onError = {
                                    isSaving = false
                                    errorMessage = "Failed to update collection. Please try again."
                                }
                            )
                        } else {
                            viewModel.addRecipeCollection(
                                RecipeCollection(
                                    name = collectionName.trim(),
                                    tag = collectionTag.trim(),
                                    imageURI = imageURI
                                ),
                                onSuccess = {
                                    collectionSaved = true
                                    isSaving = false
                                    onCreateClick()
                                },
                                onError = {
                                    isSaving = false
                                    errorMessage = "Failed to create collection. Please try again."
                                }
                            )
                        }
                    }
                },
                enabled = !isSaving && !isLoadingImage,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    when {
                        isSaving -> "Saving..."
                        !isEditing -> "Create Collection"
                        else -> "Save Changes"
                    }
                )
            }
        }
    }
}
