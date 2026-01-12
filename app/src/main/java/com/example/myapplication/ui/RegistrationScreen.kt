package com.example.myapplication.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.util.CameraHelper
import com.example.myapplication.viewmodel.RegistrationViewModel
import com.example.myapplication.viewmodel.ViewModelFactory
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // File for camera
    var imageFile by remember { mutableStateOf<File?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && imageFile != null) {
            viewModel.updatePhotoPath(imageFile!!.absolutePath)
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, open camera
            val file = CameraHelper.createImageFile(context)
            if (file != null) {
                imageFile = file
                val uri = FileProvider.getUriForFile(
                    context,
                    "com.example.myapplication.fileprovider",
                    file
                )
                imageUri = uri
                cameraLauncher.launch(uri)
            }
        }
    }

    // Photo picker launcher (fallback)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            bitmap?.let { bmp ->
                val fileName = "photo_${System.currentTimeMillis()}.jpg"
                val path = CameraHelper.saveBitmapToFile(context, bmp, fileName)
                path?.let { p -> viewModel.updatePhotoPath(p) }
            }
        }
    }

    // Conference website URL
    var showConferenceDialog by remember { mutableStateOf(false) }

    fun openCamera() {
        // Check if permission is already granted
        val permissionGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            val file = CameraHelper.createImageFile(context)
            if (file != null) {
                imageFile = file
                val uri = FileProvider.getUriForFile(
                    context,
                    "com.example.myapplication.fileprovider",
                    file
                )
                imageUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            // Request permission
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Conference Info Button
        Button(
            onClick = { showConferenceDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Conference Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // User ID Input
        OutlinedTextField(
            value = uiState.userId,
            onValueChange = { viewModel.updateUserId(it) },
            label = { Text("User ID") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = uiState.duplicateIdWarning != null
        )
        if (uiState.duplicateIdWarning != null) {
            Text(
                text = uiState.duplicateIdWarning!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Full Name Input
        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = { viewModel.updateFullName(it) },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Title Spinner
        var expandedTitle by remember { mutableStateOf(false) }
        val titles = listOf("Prof.", "Dr.", "Student")
        ExposedDropdownMenuBox(
            expanded = expandedTitle,
            onExpandedChange = { expandedTitle = !expandedTitle },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = uiState.selectedTitle,
                onValueChange = {},
                readOnly = true,
                label = { Text("Title") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTitle) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedTitle,
                onDismissRequest = { expandedTitle = false }
            ) {
                titles.forEach { title ->
                    DropdownMenuItem(
                        text = { Text(title) },
                        onClick = {
                            viewModel.updateTitle(title)
                            expandedTitle = false
                        }
                    )
                }
            }
        }

        // Registration Type Radio Group
        Text("Registration Type", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.registrationType == 1,
                    onClick = { viewModel.updateRegistrationType(1) }
                )
                Text("Full", modifier = Modifier.padding(start = 4.dp))
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.registrationType == 2,
                    onClick = { viewModel.updateRegistrationType(2) }
                )
                Text("Student", modifier = Modifier.padding(start = 4.dp))
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.registrationType == 3,
                    onClick = { viewModel.updateRegistrationType(3) }
                )
                Text("None", modifier = Modifier.padding(start = 4.dp))
            }
        }

        // Camera ImageView
        Card(
            modifier = Modifier
                .size(200.dp)
                .clickable { openCamera() },
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.photoPath != null) {
                    val bitmap = CameraHelper.loadBitmapFromPath(uiState.photoPath)
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Camera,
                            contentDescription = "Camera",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.Camera,
                        contentDescription = "Camera",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Text("Tap to take photo", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Error/Success Messages
        uiState.errorMessage?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        uiState.successMessage?.let { success ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = success,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Register Button
        Button(
            onClick = { viewModel.registerParticipant() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !uiState.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Register", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Conference Dialog
    if (showConferenceDialog) {
        Dialog(onDismissRequest = { showConferenceDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Conference Information",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Visit our conference website for more information.")
                    Button(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://www.example-conference.com")
                            }
                            context.startActivity(intent)
                            showConferenceDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Website")
                    }
                    TextButton(
                        onClick = { showConferenceDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
