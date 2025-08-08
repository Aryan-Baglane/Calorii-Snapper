package com.example.nutrisnapapp.Screen



import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.nutrisnapapp.R
import com.example.nutrisnapapp.data.repository.HomeViewModel

// Data class to manage editable fields more cleanly
data class ProfileField(val label: String, val value: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    // ✅ Use viewModel() to get the shared instance, not a new one.
    homeViewModel: HomeViewModel ,
    onSignOut: () -> Unit,
    onNotificationsToggle: (Boolean) -> Unit = {}
) {
    // ✅ Read the single state object from the ViewModel.
    val uiState by homeViewModel.uiState.collectAsState()

    // ✅ Create the lists dynamically from the ViewModel's state.
    // This ensures the UI always shows the most up-to-date data.
    val personalStats = listOf(
        ProfileField("Age", uiState.age, Icons.Default.Person),
        ProfileField("Weight", uiState.weight, Icons.Default.MonitorWeight),
        ProfileField("Height", uiState.height, Icons.Default.Straighten),
    )
    val healthGoals = listOf(
        ProfileField("Target Kcal", uiState.calorieGoal.toString(), Icons.Default.Analytics),
        ProfileField("Target Body Fat", uiState.targetBodyFat, Icons.Default.TrackChanges),
        ProfileField("Target Carbs", uiState.targetCarbsGoal, Icons.Default.Analytics),
        ProfileField("Target Protein", uiState.targetProteinGoal, Icons.Default.Analytics),
    )

    var areNotificationsEnabled by remember { mutableStateOf(true) }

    // State to manage the editing dialog (this can remain local to this screen)
    var showEditDialog by remember { mutableStateOf(false) }
    var editingField by remember { mutableStateOf<ProfileField?>(null) }


    // When the dialog is shown, pass the field to be edited
    if (showEditDialog && editingField != null) {
        EditInfoDialog(
            field = editingField!!,
            onDismiss = { showEditDialog = false },
            onSave = { newField ->
                // ✅ FIXED: Call the ViewModel to update the data.
                // This will update the UI and save to the database.
                homeViewModel.updateHealthGoal(newField)
                showEditDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                // ✅ Use user data from the collected uiState
                ProfileAvatar(uiState.userName, uiState.userEmail ?: "No email", homeViewModel)
                Spacer(modifier = Modifier.height(24.dp))
                Divider()
            }

            item {
                SectionHeader("Personal Stats")
            }
            items(personalStats) { field ->
                ProfileInfoCard(field = field, onClick = {
                    editingField = field
                    showEditDialog = true
                })
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                SectionHeader("Health Goals")
            }
            items(healthGoals) { field ->
                ProfileInfoCard(field = field, onClick = {
                    editingField = field
                    showEditDialog = true
                })
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                SectionHeader("Settings")
                SettingSwitchRow(
                    icon = Icons.Default.Notifications,
                    label = "Enable Notifications",
                    isChecked = areNotificationsEnabled,
                    onCheckedChange = {
                        areNotificationsEnabled = it
                        onNotificationsToggle(it)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ProfileAvatar(userName: String, userEmail: String, homeViewModel: HomeViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        AsyncImage(
            model = homeViewModel.uiState.collectAsState().value.userPhotoUrl,
            contentDescription = "User profile picture",
            placeholder = painterResource(id = R.drawable.ic_profile_placeholder),
            error = painterResource(id = R.drawable.ic_profile_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp) // Standard size for action icons
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = userEmail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    )
}

@Composable
fun ProfileInfoCard(field: ProfileField, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick), // Make the whole card clickable
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = field.icon,
                    contentDescription = field.label,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = field.label, style = MaterialTheme.typography.bodyLarge)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = field.value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInfoDialog(
    field: ProfileField,
    onDismiss: () -> Unit,
    onSave: (ProfileField) -> Unit
) {
    var text by remember { mutableStateOf(field.value) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${field.label}") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(field.label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                onSave(field.copy(value = text))
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SettingSwitchRow(
    icon: ImageVector,
    label: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
            }
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            )
        }
    }
}
