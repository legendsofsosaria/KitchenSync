package ca.gbc.comp3074.group88.kitchensync.screens

import android.util.Log.i
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    modifier: Modifier,
    mealEntryViewModel: MealEntryViewModel,
    recipeViewModel: RecipeViewModel,
    onViewRecipe: ((Int) -> Unit)? = null,
    mealToEditOnOpen: MealEntry? = null,
    onEditRequestHandled: () -> Unit = {}
)
{
    // Date selected in the Planner calendar and timeline
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    // Date being reviewed in Daily
    var dailySelectedDate by remember { mutableStateOf(LocalDate.now()) }

    // 0 = daily, 1 = planner
    var selectedTab by remember { mutableStateOf(0) }
    var isCalendarExpanded by remember { mutableStateOf(true) }
    val timelineStartDate = remember {
        LocalDate.now().minusYears(10)
    }

    val timelineDates = remember(timelineStartDate) {
        List(365 * 30) { index ->
            timelineStartDate.plusDays(index.toLong())
        }
    }

    val todayIndex = remember(timelineStartDate) {
        java.time.temporal.ChronoUnit.DAYS.between(
            timelineStartDate,
            LocalDate.now()
        ).toInt()
    }

    val timelineListState = rememberLazyListState(
        initialFirstVisibleItemIndex = todayIndex
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(timelineListState) {
        snapshotFlow {
            timelineListState.firstVisibleItemIndex
        }.collect { index ->
            timelineDates.getOrNull(index)?.let { date ->
                selectedDate = date
            }
        }
    }
    var showAddMealSheet by remember { mutableStateOf(false) }
    var recipeSearch by remember { mutableStateOf("") }
    var selectedRecipeID by remember { mutableStateOf<Int?>(null) }

    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var selectedStatus by remember { mutableStateOf(StatusType.PLANNED) }
    var servingsInput by remember { mutableStateOf("1") }

    // First day of the selected month
    val monthStart = selectedDate.withDayOfMonth(1)

    // First Monday displayed on the monthly calendar
    val calendarStart = monthStart.minusDays(
        (monthStart.dayOfWeek.value - 1).toLong()
    )

    // Number of weeks needed to display the month
    val calendarDays =
        monthStart.lengthOfMonth() + monthStart.dayOfWeek.value - 1

    val calendarWeeks = (calendarDays + 6) / 7

    // Get meals and recipes from Room
    val mealEntries by mealEntryViewModel.mealEntriesByDate
        .collectAsStateWithLifecycle()

    // All meal entries for the scrolling planner
    val allMealEntries by mealEntryViewModel.mealEntries
        .collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(dailySelectedDate) {
        mealEntryViewModel.getMealEntriesByDate(dailySelectedDate)
    }

    val recipes by recipeViewModel.recipes
        .collectAsStateWithLifecycle(initialValue = emptyList())


    // Only display entries for the selected date
    val meals = mealEntries
        .filter { it.date == dailySelectedDate }
        .sortedBy { it.mealType.ordinal }

    var mealToDelete by remember { mutableStateOf<MealEntry?>(null) }
    var plannerMealToView by remember { mutableStateOf<MealEntry?>(null) }
    var mealToEdit by remember { mutableStateOf<MealEntry?>(null) }
    var mealToView by remember { mutableStateOf<MealEntry?>(null) }

    LaunchedEffect(mealToEditOnOpen) {
        mealToEditOnOpen?.let { entry ->
            selectedDate = entry.date
            dailySelectedDate = entry.date
            mealToEdit = entry

            selectedRecipeID = entry.recipeID
            selectedMealType = entry.mealType
            selectedStatus = entry.status

            servingsInput = if (entry.servings % 1f == 0f) {
                entry.servings.toInt().toString()
            } else {
                entry.servings.toString()
            }

            recipeSearch = ""
            showAddMealSheet = true

            onEditRequestHandled()
        }
    }

    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CenterAlignedTopAppBar(
                title = { Text("Meal Planner", maxLines = 1) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // ---------- DAILY / PLANNER TABS ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Daily", "Planner").forEachIndexed { index, title ->
                        FilterChip(
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                            },
                            label = {
                                Text(
                                    text = title,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    color = if (selectedTab == index) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selectedTab == index) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (selectedTab == 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // ---------- PLANNER MONTH HEADER ----------
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val newDate = selectedDate.minusMonths(1).withDayOfMonth(1)
                                        val index = ChronoUnit.DAYS.between(
                                            timelineStartDate,
                                            newDate
                                        ).toInt()

                                        if (index in timelineDates.indices) {
                                            selectedDate = newDate
                                            coroutineScope.launch {
                                                timelineListState.scrollToItem(index)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous month",
                                        tint = Color(0xFFB85F83)
                                    )
                                }

                                Text(
                                    text = selectedDate.format(
                                        DateTimeFormatter.ofPattern("MMMM yyyy")
                                    ),
                                    modifier = Modifier.clickable {
                                        isCalendarExpanded = !isCalendarExpanded
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB85F83)
                                )

                                IconButton(
                                    onClick = {
                                        isCalendarExpanded = !isCalendarExpanded
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isCalendarExpanded)
                                            Icons.Default.KeyboardArrowUp
                                        else
                                            Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Toggle calendar",
                                        tint = Color(0xFFB85F83)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val newDate = selectedDate.plusMonths(1).withDayOfMonth(1)
                                        val index = ChronoUnit.DAYS.between(
                                            timelineStartDate,
                                            newDate
                                        ).toInt()

                                        if (index in timelineDates.indices) {
                                            selectedDate = newDate
                                            coroutineScope.launch {
                                                timelineListState.scrollToItem(index)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next month",
                                        tint = Color(0xFFB85F83)
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    val today = LocalDate.now()
                                    val index = ChronoUnit.DAYS.between(
                                        timelineStartDate,
                                        today
                                    ).toInt()

                                    if (index in timelineDates.indices) {
                                        selectedDate = today
                                        coroutineScope.launch {
                                            timelineListState.scrollToItem(index)
                                        }
                                    }
                                },
                                enabled = selectedDate != LocalDate.now()
                            ) {
                                Text("Today")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // ---------- COLLAPSIBLE MONTHLY CALENDAR ----------
                        if (isCalendarExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {

                                // Weekday labels
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                        .forEach { day ->

                                            Text(
                                                text = day,
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                }

                                // Calendar rows
                                repeat(calendarWeeks) { week ->

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {

                                        repeat(7) { day ->

                                            val date = calendarStart.plusDays(
                                                (week * 7 + day).toLong()
                                            )

                                            val isSelected = date == selectedDate
                                            val isCurrentMonth =
                                                date.month == selectedDate.month &&
                                                        date.year == selectedDate.year

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected)
                                                            MaterialTheme.colorScheme.primary
                                                        else
                                                            Color.Transparent
                                                    )
                                                    .clickable {
                                                        selectedDate = date

                                                        val index = ChronoUnit.DAYS.between(
                                                            timelineStartDate,
                                                            date
                                                        ).toInt()

                                                        if (index in timelineDates.indices) {
                                                            coroutineScope.launch {
                                                                timelineListState.scrollToItem(index)
                                                            }
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(0.dp)
                                                ) {
                                                    Text(
                                                        text = date.dayOfMonth.toString(),
                                                        fontSize = 12.sp,
                                                        lineHeight = 14.sp,
                                                        color = when {
                                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                                            !isCurrentMonth -> MaterialTheme.colorScheme.outline
                                                            else -> MaterialTheme.colorScheme.onBackground
                                                        }
                                                    )

                                                    val hasPlanned = allMealEntries.any {
                                                        it.date == date && it.status == StatusType.PLANNED
                                                    }

                                                    val hasLogged = allMealEntries.any {
                                                        it.date == date && it.status == StatusType.LOGGED
                                                    }

                                                    if (hasPlanned || hasLogged) {
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            if (hasPlanned) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .background(
                                                                            if (isSelected)
                                                                                MaterialTheme.colorScheme.onPrimary
                                                                            else
                                                                                MaterialTheme.colorScheme.primary,
                                                                            CircleShape
                                                                        )
                                                                )
                                                            }

                                                            if (hasLogged) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .background(
                                                                            Color(0xFF75B894),
                                                                            CircleShape
                                                                        )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider()

                        LazyColumn(
                            state = timelineListState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(timelineDates) { date ->

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = date.format(
                                                    DateTimeFormatter.ofPattern(
                                                        "EEE, MMM d, yyyy"
                                                    )
                                                ),
                                                style = MaterialTheme.typography.titleMedium
                                            )

                                            IconButton(
                                                onClick = {
                                                    selectedDate = date

                                                    mealToEdit = null
                                                    recipeSearch = ""
                                                    selectedRecipeID = null
                                                    selectedMealType = MealType.LUNCH
                                                    selectedStatus = StatusType.PLANNED
                                                    servingsInput = "1"

                                                    showAddMealSheet = true
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add meal for $date",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        // Meals scheduled for this date
                                        val dayMeals = allMealEntries
                                            .filter { it.date == date }
                                            .sortedBy { it.mealType.ordinal }


                                        if (dayMeals.isEmpty()) {
                                            Text(
                                                text = "No meals planned",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        } else {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                MealType.entries.forEach { mealType ->
                                                    val mealsForType = dayMeals.filter {
                                                        it.mealType == mealType
                                                    }

                                                    if (mealsForType.isNotEmpty()) {
                                                        Surface(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = MaterialTheme.colorScheme.surface,
                                                            border = BorderStroke(
                                                                1.dp,
                                                                Color(0xFFD4CCD1)
                                                            )
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(
                                                                    horizontal = 12.dp,
                                                                    vertical = 8.dp
                                                                ),
                                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Text(
                                                                    text = mealType.name.lowercase()
                                                                        .replaceFirstChar { it.uppercase() },
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = Color(0xFFB85F83)
                                                                )

                                                                Spacer(modifier = Modifier.height(2.dp))

                                                                mealsForType.forEachIndexed { index, entry ->
                                                                    val recipe = recipes.find {
                                                                        it.recipeID == entry.recipeID
                                                                    }

                                                                    if (index > 0) {
                                                                        HorizontalDivider(
                                                                            color = Color(0xFFF1E9ED)
                                                                        )
                                                                    }


                                                                    val actionWidth = 104.dp
                                                                    val actionWidthPx = with(LocalDensity.current) {
                                                                        actionWidth.toPx()
                                                                    }

                                                                    var offsetX by remember(entry.entryID) {
                                                                        mutableFloatStateOf(0f)
                                                                    }

                                                                    val animatedOffsetX by animateFloatAsState(
                                                                        targetValue = offsetX,
                                                                        label = "Planner meal swipe"
                                                                    )

                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(IntrinsicSize.Min)
                                                                            .clip(RoundedCornerShape(8.dp))
                                                                    ) {
                                                                        // Actions revealed when swiping left
                                                                        Row(
                                                                            modifier = Modifier
                                                                                .align(Alignment.CenterEnd)
                                                                                .width(actionWidth)
                                                                                .fillMaxHeight(),
                                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                        ) {
                                                                            Surface(
                                                                                modifier = Modifier
                                                                                    .weight(1f)
                                                                                    .fillMaxHeight(),
                                                                                color = MaterialTheme.colorScheme.primary,
                                                                                shape = RoundedCornerShape(8.dp),
                                                                                onClick = {
                                                                                    offsetX = 0f
                                                                                    mealToEdit = entry
                                                                                    selectedRecipeID = entry.recipeID
                                                                                    selectedMealType = entry.mealType
                                                                                    selectedStatus = entry.status
                                                                                    servingsInput = entry.servings.toString()
                                                                                    recipeSearch = ""
                                                                                    showAddMealSheet = true
                                                                                }
                                                                            ) {
                                                                                Box(contentAlignment = Alignment.Center) {
                                                                                    Icon(
                                                                                        Icons.Default.Edit,
                                                                                        contentDescription = "Edit meal",
                                                                                        tint = Color.White,
                                                                                        modifier = Modifier.size(18.dp)
                                                                                    )
                                                                                }
                                                                            }

                                                                            Surface(
                                                                                modifier = Modifier
                                                                                    .weight(1f)
                                                                                    .fillMaxHeight(),
                                                                                color = Color(0xFFFFD6E6),
                                                                                shape = RoundedCornerShape(8.dp),
                                                                                onClick = {
                                                                                    offsetX = 0f
                                                                                    mealToDelete = entry
                                                                                }
                                                                            ) {
                                                                                Box(contentAlignment = Alignment.Center) {
                                                                                    Icon(
                                                                                        Icons.Default.Delete,
                                                                                        contentDescription = "Delete meal",
                                                                                        tint = Color(0xFFB83B65),
                                                                                        modifier = Modifier.size(18.dp)
                                                                                    )
                                                                                }
                                                                            }
                                                                        }

                                                                        // Recipe row in front of the actions
                                                                        Row(
                                                                            modifier = Modifier
                                                                                .fillMaxWidth()
                                                                                .offset {
                                                                                    IntOffset(animatedOffsetX.roundToInt(), 0)
                                                                                }
                                                                                .draggable(
                                                                                    orientation = Orientation.Horizontal,
                                                                                    state = rememberDraggableState { delta ->
                                                                                        offsetX = (offsetX + delta)
                                                                                            .coerceIn(-actionWidthPx, 0f)
                                                                                    },
                                                                                    onDragStopped = {
                                                                                        offsetX = if (offsetX < -actionWidthPx / 2) {
                                                                                            -actionWidthPx
                                                                                        } else {
                                                                                            0f
                                                                                        }
                                                                                    }
                                                                                )
                                                                                .clip(RoundedCornerShape(8.dp))
                                                                                .background(MaterialTheme.colorScheme.surface)
                                                                                .fillMaxHeight()
                                                                                .clickable {
                                                                                    plannerMealToView = entry
                                                                                }
                                                                                .padding(vertical = 2.dp),
                                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            Text(
                                                                                text = recipe?.name ?: "Unknown Recipe",
                                                                                modifier = Modifier.weight(1f),
                                                                                style = MaterialTheme.typography.bodyMedium,
                                                                                color = MaterialTheme.colorScheme.onSurface
                                                                            )

                                                                            Spacer(Modifier.width(8.dp))

                                                                            Text(
                                                                                text = if (entry.status == StatusType.LOGGED)
                                                                                    "Logged" else "Planned",
                                                                                style = MaterialTheme.typography.labelSmall,
                                                                                color = Color(0xFFB85F83)
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val dailyScrollState = rememberScrollState()
                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // ---------- DAILY DATE NAVIGATION ----------
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    dailySelectedDate = dailySelectedDate.minusDays(1)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous day",
                                    tint = Color(0xFFB85F83)
                                )
                            }

                            Text(
                                text = dailySelectedDate.format(
                                    DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB85F83)
                            )

                            IconButton(
                                onClick = {
                                    dailySelectedDate = dailySelectedDate.plusDays(1)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next day",
                                    tint = Color(0xFFB85F83)
                                )
                            }

                            TextButton(
                                onClick = {
                                    dailySelectedDate = LocalDate.now()
                                },
                                enabled = dailySelectedDate != LocalDate.now()
                            ) {
                                Text("Today")
                            }
                        }

                        // Actual meals retrieved from Room
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(dailyScrollState),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (meals.isEmpty()) {
                                Text(
                                    text = "No meals planned for ${
                                        dailySelectedDate.format(
                                            dateFormatter
                                        )
                                    }",
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            MealType.entries.forEach { mealType ->

                                val mealsForType = meals.filter {
                                    it.mealType == mealType
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = Color(0xFFD4CCD1)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 6.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {

                                        // ---------- MEAL TYPE HEADER ----------
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = mealType.name.lowercase()
                                                    .replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB85F83)
                                            )

                                            val typeCalories = mealsForType
                                                .filter { it.status == StatusType.LOGGED }
                                                .sumOf { entry ->
                                                    val recipe = recipes.find {
                                                        it.recipeID == entry.recipeID
                                                    }

                                                    (recipe?.calories ?: 0).toDouble() *
                                                            entry.servings.toDouble()
                                                }
                                                .roundToInt()

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "$typeCalories kcal",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )

                                                IconButton(
                                                    onClick = {
                                                        mealToEdit = null
                                                        recipeSearch = ""
                                                        selectedRecipeID = null
                                                        selectedMealType = mealType
                                                        selectedStatus = StatusType.LOGGED
                                                        servingsInput = "1"

                                                        showAddMealSheet = true
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = "Log ${mealType.name.lowercase()}",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }

                                        if (mealsForType.isEmpty()) {
                                            Text(
                                                text = "No meals logged",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(
                                                    start = 8.dp,
                                                    bottom = 8.dp
                                                )
                                            )
                                        }

                                        mealsForType.forEach { entry ->
                                            val recipe = recipes.find {
                                                it.recipeID == entry.recipeID
                                            }

                                            val actionWidth = 160.dp
                                            val actionWidthPx = with(LocalDensity.current) {
                                                actionWidth.toPx()
                                            }

                                            var offsetX by remember(entry.entryID) {
                                                mutableFloatStateOf(0f)
                                            }

                                            val animatedOffsetX by animateFloatAsState(
                                                targetValue = offsetX,
                                                label = "Meal card swipe"
                                            )

                                            // SWIPE ACTIONS BEHIND MEAL CARD (Edit, Delete)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Min)
                                                    .clip(MaterialTheme.shapes.medium)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterEnd)
                                                        .width(actionWidth)
                                                        .fillMaxHeight(),
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    // Edit
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight(),
                                                        shape = MaterialTheme.shapes.medium,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        onClick = {
                                                            mealToEdit = entry

                                                            selectedRecipeID = entry.recipeID
                                                            selectedMealType = entry.mealType
                                                            selectedStatus = entry.status
                                                            servingsInput =
                                                                entry.servings.toString()
                                                            recipeSearch = ""

                                                            showAddMealSheet = true
                                                        }
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = "Edit meal",
                                                                tint = Color.White
                                                            )
                                                            Text(
                                                                "Edit",
                                                                color = Color.White
                                                            )
                                                        }
                                                    }

                                                    // Delete
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight(),
                                                        shape = MaterialTheme.shapes.medium,
                                                        color = Color(0xFFFFD6E6),
                                                        onClick = {
                                                            mealToDelete = entry
                                                        }
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Delete,
                                                                contentDescription = "Delete meal",
                                                                tint = Color(0xFFB83B65)
                                                            )
                                                            Text(
                                                                "Delete",
                                                                color = Color(0xFFB83B65)
                                                            )
                                                        }
                                                    }
                                                }

                                                // ---------- MEAL CARD ----------
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .offset {
                                                            IntOffset(
                                                                animatedOffsetX.roundToInt(),
                                                                0
                                                            )
                                                        }
                                                        .draggable(
                                                            orientation = Orientation.Horizontal,
                                                            state = rememberDraggableState { delta ->
                                                                offsetX = (offsetX + delta)
                                                                    .coerceIn(-actionWidthPx, 0f)
                                                            },
                                                            onDragStopped = {
                                                                offsetX =
                                                                    if (offsetX < -actionWidthPx / 2) {
                                                                        -actionWidthPx
                                                                    } else {
                                                                        0f
                                                                    }
                                                            }
                                                        )
                                                        .clickable {
                                                            plannerMealToView = entry
                                                        }
                                                        .background(
                                                            color = MaterialTheme.colorScheme.surface,
                                                            shape = MaterialTheme.shapes.medium
                                                        )
                                                        .padding(
                                                            horizontal = 12.dp,
                                                            vertical = 8.dp
                                                        ),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            // Left: meal details
                                                            Column(
                                                                modifier = Modifier.weight(1f),
                                                                verticalArrangement = Arrangement.spacedBy(
                                                                    4.dp
                                                                )
                                                            ) {
                                                                Text(
                                                                    text = recipe?.name
                                                                        ?: "Unknown Recipe",
                                                                    style = MaterialTheme.typography.bodyMedium
                                                                )

                                                                if (recipe != null) {
                                                                    val servingsText = if (entry.servings % 1f == 0f) {
                                                                        entry.servings.toInt().toString()
                                                                    } else {
                                                                        entry.servings.toString()
                                                                    }

                                                                    val calories = ((recipe.calories ?: 0) * entry.servings).roundToInt()

                                                                    Text(
                                                                        text = "$calories kcal · $servingsText ${
                                                                            if (entry.servings == 1f) "serving" else "servings"
                                                                        }",
                                                                        style = MaterialTheme.typography.bodySmall,
                                                                        color = MaterialTheme.colorScheme.secondary
                                                                    )
                                                                }
                                                            }

                                                            // Right: status and checkmark
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                val isLogged = entry.status == StatusType.LOGGED

                                                                Text(
                                                                    text = if (isLogged) "Logged" else "Planned",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.primary
                                                                )

                                                                Surface(
                                                                    modifier = Modifier.size(32.dp),
                                                                    shape = MaterialTheme.shapes.small,
                                                                    color = if (isLogged)
                                                                        MaterialTheme.colorScheme.primary
                                                                    else
                                                                        MaterialTheme.colorScheme.onPrimary,
                                                                    border = BorderStroke(
                                                                        1.dp,
                                                                        MaterialTheme.colorScheme.primary
                                                                    ),
                                                                    onClick = {
                                                                        mealEntryViewModel.updateMealEntry(
                                                                            entry.copy(
                                                                                status = if (isLogged)
                                                                                    StatusType.PLANNED
                                                                                else
                                                                                    StatusType.LOGGED
                                                                            )
                                                                        )
                                                                    }
                                                                ) {
                                                                    Box(contentAlignment = Alignment.Center) {
                                                                        Icon(
                                                                            imageVector = Icons.Default.Check,
                                                                            contentDescription = if (isLogged)
                                                                                "Mark as planned"
                                                                            else
                                                                                "Mark as eaten",
                                                                            modifier = Modifier.size(16.dp),
                                                                            tint = if (isLogged)
                                                                                MaterialTheme.colorScheme.onPrimary
                                                                            else
                                                                                MaterialTheme.colorScheme.primary
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Add meal button


                if (mealToDelete != null) {
                    AlertDialog(
                        onDismissRequest = {
                            mealToDelete = null
                        },
                        title = {
                            Text("Delete Meal?")
                        },
                        text = {
                            Text("This will remove the meal from your planner.")
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    mealToDelete?.let { entry ->
                                        mealEntryViewModel.deleteMealEntry(entry)
                                    }
                                    mealToDelete = null
                                }
                            ) {
                                Text(
                                    "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    mealToDelete = null
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = {
                mealToEdit = null
                recipeSearch = ""
                selectedRecipeID = null
                selectedMealType = MealType.LUNCH
                selectedStatus = StatusType.PLANNED
                servingsInput = "1"

                showAddMealSheet = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Filled.Add, "Add meal to planner")
        }
    }


    plannerMealToView?.let { entry ->
        val recipe = recipes.find { it.recipeID == entry.recipeID }

        val mealTypeText = entry.mealType.name.lowercase()
            .replaceFirstChar { it.uppercase() }

        val statusText = entry.status.name.lowercase()
            .replaceFirstChar { it.uppercase() }

        val servingsText = if (entry.servings % 1f == 0f) {
            entry.servings.toInt().toString()
        } else {
            entry.servings.toString()
        }

        val calories = ((recipe?.calories ?: 0) * entry.servings).roundToInt()
        val protein = ((recipe?.protein ?: 0) * entry.servings).roundToInt()
        val carbs = ((recipe?.carbs ?: 0) * entry.servings).roundToInt()
        val fat = ((recipe?.fat ?: 0) * entry.servings).roundToInt()

        ModalBottomSheet(
            onDismissRequest = { plannerMealToView = null },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            ),
            sheetGesturesEnabled = false,
            dragHandle = null,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = recipe?.name ?: "Unknown Recipe",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "$mealTypeText · $statusText · $servingsText ${if (entry.servings == 1f) "serving" else "servings"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA34F73)
                        )
                    }

                    IconButton(
                        onClick = { plannerMealToView = null }
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                HorizontalDivider(
                    color = Color(0xFFE2D6DE)
                )

                // Nutrition summary
                Text(
                    text = "Nutrition",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NutritionDetailCard(
                        label = "Calories",
                        value = "$calories kcal",
                        modifier = Modifier.weight(1f)
                    )

                    NutritionDetailCard(
                        label = "Protein",
                        value = "$protein g",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NutritionDetailCard(
                        label = "Carbs",
                        value = "$carbs g",
                        modifier = Modifier.weight(1f)
                    )

                    NutritionDetailCard(
                        label = "Fat",
                        value = "$fat g",
                        modifier = Modifier.weight(1f)
                    )
                }




                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // View recipe button
                    OutlinedButton(
                        onClick = {
                            plannerMealToView = null
                            onViewRecipe?.invoke(entry.recipeID)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFF5F3F4),
                            contentColor = Color(0xFF383238)
                        ),
                        border = BorderStroke(
                            1.dp,
                            Color(0xFFD4CCD1)
                        )
                    ) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("View Recipe")
                    }
                    // Edit button
                    Button(
                        onClick = {
                            plannerMealToView = null

                            mealToEdit = entry
                            selectedRecipeID = entry.recipeID
                            selectedMealType = entry.mealType
                            selectedStatus = entry.status
                            servingsInput = servingsText
                            recipeSearch = ""

                            showAddMealSheet = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(4.dp))
                        Text("Edit Meal")
                    }

                    // Delete button
                    TextButton(
                        onClick = {
                            plannerMealToView = null
                            mealToDelete = entry
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFB83B65)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Delete Meal",
                            color = Color(0xFFB83B65)
                        )
                    }
                }
            }
        }
    }

    // ---------- MEAL DETAILS POPUP ----------
    mealToView?.let { entry ->

        val recipe = recipes.find { it.recipeID == entry.recipeID }

        val berry = Color(0xFF512C3D)
        val rose = Color(0xFFCF7D93)
        val mutedText = Color(0xFF956A7C)

        val servingsText = if (entry.servings % 1f == 0f) {
            entry.servings.toInt().toString()
        } else {
            entry.servings.toString()
        }

        val mealType = entry.mealType.name.lowercase()
            .replaceFirstChar { it.uppercase() }

        val status = entry.status.name.lowercase()
            .replaceFirstChar { it.uppercase() }

        AlertDialog(
            onDismissRequest = { mealToView = null },

            shape = RoundedCornerShape(28.dp),
            containerColor = Color(0xFFFFF8FA),

            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "MEAL DETAILS",
                            style = MaterialTheme.typography.labelSmall,
                            color = rose
                        )

                        Text(
                            text = recipe?.name ?: "Unknown Recipe",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = berry
                        )
                    }

                    IconButton(
                        onClick = { mealToView = null }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = mutedText
                        )
                    }
                }
            },

            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Meal information
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFFF9E4E9)
                        ) {
                            Text(
                                text = mealType,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                                color = berry,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFFF9E4E9)
                        ) {
                            Text(
                                text = status,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                                color = berry,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Text(
                        text = "$servingsText ${
                            if (entry.servings == 1f) "serving" else "servings"
                        }",
                        color = mutedText,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    HorizontalDivider(
                        color = Color(0xFFE7CBD3)
                    )

                    Text(
                        text = "Nutrition Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = berry
                    )

                    if (recipe != null) {
                        val calories = ((recipe.calories ?: 0) * entry.servings).roundToInt()
                        val protein = ((recipe.protein ?: 0) * entry.servings).roundToInt()
                        val carbs = ((recipe.carbs ?: 0) * entry.servings).roundToInt()
                        val fat = ((recipe.fat ?: 0) * entry.servings).roundToInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            NutritionDetailCard(
                                "Calories",
                                "$calories kcal",
                                Modifier.weight(1f)
                            )

                            NutritionDetailCard(
                                "Protein",
                                "$protein g",
                                Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NutritionDetailCard(
                                "Carbs",
                                "$carbs g",
                                Modifier.weight(1f)
                            )

                            NutritionDetailCard(
                                "Fat",
                                "$fat g",
                                Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = "Nutrition information unavailable.",
                            color = mutedText
                        )
                    }
                }
            },

            confirmButton = {
                Button(
                    onClick = {
                        mealToEdit = entry
                        selectedRecipeID = entry.recipeID
                        selectedMealType = entry.mealType
                        selectedStatus = entry.status
                        servingsInput = servingsText
                        recipeSearch = ""

                        mealToView = null
                        showAddMealSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = rose,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Edit Meal")
                }
            }
        )
    }

    if (showAddMealSheet) {
        val selectedRecipe = recipes.find { it.recipeID == selectedRecipeID }

        val servingsValue = servingsInput.toFloatOrNull()?.takeIf { it > 0f } ?: 1f

        fun scaledValue(value: Int?): Int {
            return ((value ?: 0) * servingsValue).roundToInt()
        }
        ModalBottomSheet(
            onDismissRequest = {
                showAddMealSheet = false
                mealToEdit = null
            },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            ),
            sheetGesturesEnabled = false,
            dragHandle = null,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 16.dp
                    )
            ) {
                // ---------- HEADER ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (mealToEdit == null) "Add Meal" else "Edit Meal",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    IconButton(
                        onClick = {
                            showAddMealSheet = false
                            mealToEdit = null
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF8E7B84)
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                    color = Color(0xFFE2DDE1)
                )

                // ---------- SCROLLABLE FORM ----------
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Choose a recipe",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )


                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD4CCD1))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = recipeSearch,
                                onValueChange = { recipeSearch = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFF383238)
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (recipeSearch.isEmpty()) {
                                            Text(
                                                text = "Search saved recipes...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFF777078)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }

                    val filteredRecipes = recipes.filter {
                        it.name.contains(recipeSearch, ignoreCase = true)
                    }

                    // Scrollable recipe list
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(
                            1.dp,
                            Color(0xFFD4CCD1)
                        )
                    ) {
                        LazyColumn(
                            modifier = Modifier.height(125.dp),
                            contentPadding = PaddingValues(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (filteredRecipes.isEmpty()) {
                                item {
                                    Text(
                                        text = "No matching recipes found.",
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            items(filteredRecipes) { recipe ->
                                val isSelected =
                                    selectedRecipeID == recipe.recipeID

                                Surface(
                                    onClick = {
                                        selectedRecipeID = recipe.recipeID
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected)
                                        Color(0xFFF8DFEA)
                                    else
                                        Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 8.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement =
                                                Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = recipe.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected)
                                                    FontWeight.SemiBold
                                                else
                                                    FontWeight.Normal,
                                                color = Color(0xFF383238)
                                            )

                                            Text(
                                                text = "${recipe.calories ?: 0} kcal per serving",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF777078)
                                            )
                                        }

                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFFB85F83),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    // ---------- MEAL TYPE ----------
                    Text(
                        text = "Meal Type",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        MealType.entries.toList()
                            .chunked(3)
                            .forEach { rowTypes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    rowTypes.forEach { type ->
                                        FilterChip(
                                            selected = selectedMealType == type,
                                            onClick = {
                                                selectedMealType = type
                                            },
                                            modifier = Modifier.weight(1f),
                                            label = {
                                                Text(
                                                    text = type.name.lowercase()
                                                        .replaceFirstChar {
                                                            it.uppercase()
                                                        },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    textAlign = TextAlign.Center,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selectedMealType == type) {
                                                        Color.White
                                                    } else {
                                                        Color(0xFF383238)
                                                    }
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = Color.White,
                                                selectedContainerColor =
                                                    MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = Color.White
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                if (selectedMealType == type)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    Color(0xFFD4CCD1)
                                            )
                                        )
                                    }
                                }
                            }
                    }

                    // ---------- SERVINGS ----------
                    Text(
                        text = "Servings",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = servingsInput,
                        onValueChange = { servingsInput = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF383238)
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        modifier = Modifier
                            .width(100.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color(0xFFD4CCD1)
                        )
                    )

                    if (selectedRecipe != null) {
                        Text(
                            text = "Nutrition Preview",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                NutritionPreviewCard(
                                    label = "Calories",
                                    value = "${scaledValue(selectedRecipe.calories)} kcal",
                                    accent = Color(0xFFE889A9),
                                    modifier = Modifier.weight(1f)
                                )

                                NutritionPreviewCard(
                                    label = "Protein",
                                    value = "${scaledValue(selectedRecipe.protein)} g",
                                    accent = Color(0xFF8FD18B),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                NutritionPreviewCard(
                                    label = "Carbs",
                                    value = "${scaledValue(selectedRecipe.carbs)} g",
                                    accent = Color(0xFFF0C75E),
                                    modifier = Modifier.weight(1f)
                                )

                                NutritionPreviewCard(
                                    label = "Fat",
                                    value = "${scaledValue(selectedRecipe.fat)} g",
                                    accent = Color(0xFFB88AD8),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // ---------- STATUS ----------
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            StatusType.PLANNED,
                            StatusType.LOGGED
                        ).forEach { status ->
                            val isSelected = selectedStatus == status

                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedStatus = status
                                },
                                modifier = Modifier.weight(1f),
                                label = {
                                    Text(
                                        text = status.name.lowercase()
                                            .replaceFirstChar { it.uppercase() },
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = if (isSelected) {
                                            Color.White
                                        } else {
                                            Color(0xFF383238)
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White,
                                    selectedContainerColor =
                                        MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        Color(0xFFD4CCD1)
                                )
                            )
                        }
                    }
                }

                // ---------- FIXED BOTTOM ACTIONS ----------
                HorizontalDivider(color = Color(0xFFE2DDE1))

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        val recipeID = selectedRecipeID
                        val servings = servingsInput.toFloatOrNull()

                        if (
                            recipeID != null &&
                            servings != null &&
                            servings > 0f &&
                            servings.isFinite()
                        ) {
                            if (mealToEdit == null) {
                                val newMealEntry = MealEntry(
                                    userID = 1,
                                    date = if (selectedTab == 0)
                                        dailySelectedDate
                                    else
                                        selectedDate,
                                    mealType = selectedMealType,
                                    recipeID = recipeID,
                                    servings = servings,
                                    status = selectedStatus
                                )

                                mealEntryViewModel.addMealEntry(newMealEntry)
                            } else {
                                val updatedMealEntry = mealToEdit!!.copy(
                                    recipeID = recipeID,
                                    mealType = selectedMealType,
                                    servings = servings,
                                    status = selectedStatus
                                )

                                mealEntryViewModel.updateMealEntry(updatedMealEntry)
                            }

                            showAddMealSheet = false
                            mealToEdit = null
                        }
                    },
                    enabled = selectedRecipeID != null &&
                            (servingsInput.toFloatOrNull()?.let {
                                it > 0f && it.isFinite()
                            } == true),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        if (mealToEdit == null)
                            "Save Meal"
                        else
                            "Save Changes"
                    )
                }

                if (mealToEdit != null) {
                    TextButton(
                        onClick = {
                            mealToDelete = mealToEdit
                            showAddMealSheet = false
                            mealToEdit = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFB83B65),
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Delete Meal",
                            color = Color(0xFFB83B65)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

            }
        }
    }

}


@Composable
private fun NutritionDetailCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val accentColor = when (label) {
        "Calories" -> Color(0xFFE98EB2)
        "Protein" -> Color(0xFFA5D8A4)
        "Carbs" -> Color(0xFFF0C66D)
        "Fat" -> Color(0xFFBE90CD)
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2DDE1))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .background(
                        accentColor,
                        RoundedCornerShape(50.dp)
                    )
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF777078)
                )

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF383238)
                )
            }
        }
    }
}

@Composable
private fun NutritionPreviewCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2DDE1))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(accent, RoundedCornerShape(50))
            )

            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8E7B84)
                )

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF3F2B34)
                )
            }
        }
    }
}