package com.example.nutrisnapapp.Screen




import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nutrisnapapp.R // For the placeholder drawable
import com.example.nutrisnapapp.coloredShadow
import com.example.nutrisnapapp.components.CustomDrawer
import com.example.nutrisnapapp.data.model.Meal

import com.example.nutrisnapapp.data.viewModel.CustomDrawerState
import com.example.nutrisnapapp.data.repository.HomeViewModel
import com.example.nutrisnapapp.data.viewModel.NavigationItem
import com.example.nutrisnapapp.data.viewModel.isOpened
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.Alignment


import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.VectorProperty
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp


import kotlin.math.roundToInt
import kotlin.random.Random


@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(

    navController: NavController,
    onNavigateToProfile: () -> Unit
) {
    val homeViewModel: HomeViewModel = viewModel()

    var drawerState by remember { mutableStateOf(CustomDrawerState.Closed) }
    var selectedNavigationItem by remember { mutableStateOf(NavigationItem.Home) }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current.density

    val screenWidth = remember {
        derivedStateOf { (configuration.screenWidthDp * density).roundToInt() }
    }
    val offsetValue by remember { derivedStateOf { (screenWidth.value / 4.5).dp } }
    val animatedOffset by animateDpAsState(
        targetValue = if (drawerState.isOpened()) offsetValue else 0.dp,
        label = "Animated Offset"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (drawerState.isOpened()) 0.9f else 1f,
        label = "Animated Scale"
    )


    BackHandler(enabled = drawerState.isOpened()) {
        drawerState = CustomDrawerState.Closed
    }



    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .fillMaxSize()
    ) {
        CustomDrawer(
            selectedNavigationItem = selectedNavigationItem,
            onNavigationItemClick = { clickedItem ->
                selectedNavigationItem = clickedItem
                drawerState = CustomDrawerState.Closed

                val route = clickedItem.route

                if (navController.currentDestination?.route != route) {
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            },
            onCloseClick = { drawerState = CustomDrawerState.Closed },

            )
        MainContent(
            modifier = Modifier
                .offset(x = animatedOffset)
                .scale(scale = animatedScale)
                .coloredShadow(
                    color = Color.Black,
                    alpha = 0.1f,
                    shadowRadius = 50.dp
                ),
            drawerState = drawerState,
            onDrawerClick = { drawerState = it },
            onNavigateToProfile = onNavigateToProfile,
            homeViewModel = homeViewModel,
            navController = navController // ✅ Pass NavController to MainContent
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    drawerState: CustomDrawerState,
    onDrawerClick: (CustomDrawerState) -> Unit,
    homeViewModel: HomeViewModel,
    navController: NavController, // ✅ Accept NavController
    onNavigateToProfile: () -> Unit = {},
) {
//    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiState by homeViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val cameraPermissionState = rememberPermissionState(
        permission = Manifest.permission.CAMERA
    )
    LaunchedEffect(Unit) {
        homeViewModel.fetchTodaysMeals()
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            bitmap?.let {
                homeViewModel.analyzeAndSaveMeal(it)
            }
        }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
                homeViewModel.analyzeAndSaveMeal(bitmap.copy(Bitmap.Config.ARGB_8888, true))
            }
        }
    )

    if (uiState.showImageSourceDialog) {
        ImageSourceDialog(
            onDismiss = homeViewModel::onDialogDismiss,
            onTakePhoto = {
                if (cameraPermissionState.status.isGranted) {
                    cameraLauncher.launch()
                } else {
                    cameraPermissionState.launchPermissionRequest()
                }
            },
            onChooseFromGallery = { galleryLauncher.launch("image/*") }
        )
    }

//    LaunchedEffect(uiState.errorMessage) {
//        scope.launch {
//            snackbarHostState.showSnackbar(uiState.errorMessage ?: "")
//        }
//    }

    Scaffold(
//        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
            .clickable(enabled = drawerState == CustomDrawerState.Opened) {
                onDrawerClick(CustomDrawerState.Closed)
            },
        topBar = {
            TopAppBar(
                title = { Text("Calorii Snapper", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) },
                navigationIcon = {
                    IconButton(onClick = { onDrawerClick(CustomDrawerState.Opened) }) {
                        Icon(Icons.Default.Menu, "Open Drawer")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) { /* ... */ }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = homeViewModel::onAddMealClicked) {
                Icon(painterResource(R.drawable.camera), "Add a meal photo", modifier.size(30.dp))
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Text(
                        text = "Welcome, ${uiState.userName}",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                item {
                    DailySummaryCard(
                        totalCalories = uiState.totalCalories,
                        protein = uiState.totalProtein,
                        carbs = uiState.totalCarbs,
                        fat = uiState.totalFat,
                        homeViewModel = homeViewModel
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    Text(
                        text = "Today's Meals",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // ✅ Use the meal's title to navigate on click
                items(uiState.todaysMeals.size) { index ->
                    val meal = uiState.todaysMeals[index]
                    MealItemCard(
                        meal = meal,
                        onClick = {
                            // You need to set up this route in your NavHost
                            navController.navigate("mealDetail/${meal.food_item}")
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            if (uiState.isLoading) {
                LoadingIndicator(modifier = Modifier.align(Alignment.BottomCenter).size(100.dp))
            }
        }
    }
}


@Composable
fun ImageSourceDialog(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onChooseFromGallery: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Meal") },
        text = { Text("How would you like to add a meal photo?") },
        confirmButton = {
            TextButton(onClick = {
                onTakePhoto()
            }) {
                Text("Take Photo")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onChooseFromGallery()
            }) {
                Text("From Gallery")
            }
        }
    )
}

@ExperimentalMaterial3ExpressiveApi
@Composable
fun DailySummaryCard(totalCalories: Int, protein: Int, carbs: Int, fat: Int, homeViewModel: HomeViewModel) {
    val uiState = homeViewModel.uiState.collectAsState()
    val calorieGoal = uiState.value.calorieGoal.toFloat()
    val progress = (totalCalories / calorieGoal).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(Color(0xFFFFe4d9))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Today's Summary", style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Monospace,fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Box(contentAlignment = Alignment.Center) {
                CircularWavyProgressIndicator(
                    progress = {progress},
                    modifier = Modifier.size(160.dp),
                    color = Color(0xFFa760aa),
                    trackColor = Color(0xFFdd6e92),
                    stroke = WavyProgressIndicatorDefaults.circularTrackStroke,
                    waveSpeed = 15.dp,
                    amplitude = {10f}
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$totalCalories",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "/ ${calorieGoal.toInt()} kcal",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                barComponent(
                    image = R.drawable.outline_body_fat_24,
                    title = "Body Fat",
                    value = uiState.value.totalFat,
                    height = 170.dp,
                    barColor = Color.Red.copy(alpha = 0.3f)
                )
                barComponent(
                    image = R.drawable.icons8_carbs_50,
                    title = "Carbs",
                    value = carbs,
                    height = 170.dp,
                    barColor = Color.Blue.copy(alpha = 0.3f)
                )
                barComponent(
                    image = R.drawable.icons8_protein_color,
                    title = "Protein",
                    value = protein,
                    height = 170.dp,
                    barColor = Color(0xFFff9e22).copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
fun barComponent(
    image : Int,
    title: String,
    value : Int,
    height : Dp,
    barColor : Color,

    ){
    Box(
        modifier = Modifier
            .width(90.dp)
            .padding(4.dp)
            .height(height)
            .background(
                barColor,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ),
    ){
        Column(modifier = Modifier.padding(top = 8.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(barColor, shape = RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center

            ){
                Image(
                    painter = painterResource(id = image),
                    contentDescription = "Body Fat Icon",
                    modifier = Modifier.size(40.dp)
                )
            }
            Column(modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun barComponentPreview(){
    barComponent(R.drawable.outline_body_fat_24,"Calories", 100, 170.dp, Color.Red.copy(alpha = 0.3f))
}

@Composable
fun MacroStat(name: String, value: Int, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "$value$unit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// ✅ Add onClick parameter and apply clickable modifier
@Composable
fun MealItemCard(meal: Meal, onClick: () -> Unit) {

    val color = Color(Random.nextLong()).copy(alpha = 0.3f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color, shape = RoundedCornerShape(20.dp))

            .clickable { onClick() }, // Make the whole card clickable





    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.icons8_international_food_50),
                contentDescription = meal.food_item,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(12.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(meal.food_item, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${meal.nutrition_facts.calories} kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}