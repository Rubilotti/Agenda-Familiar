package com.example.agendafamiliar.ui


// AgendaScreen.kt
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.agendafamiliar.data.Event
import com.example.agendafamiliar.data.EventType
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaRecorder
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.draw.clip
import com.example.agendafamiliar.viewmodel.AgendaViewModel
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import android.os.Looper
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.graphics.Color
import com.example.agendafamiliar.QuickActionsBottomSheet
import com.example.agendafamiliar.data.RepetitionType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AgendaScreen(
    selectedDate: Date?,
    viewModel: AgendaViewModel,
    onDateChanged: (Date) -> Unit
) {
    var expanded by remember { mutableStateOf<Event?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var selectedQuickAction: String? by remember { mutableStateOf(null) }

    val initialPage = remember(selectedDate) {
        val baseDate = Calendar.getInstance().apply {
            time = Date()
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val targetDate = Calendar.getInstance().apply {
            time = selectedDate ?: Date()
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = (targetDate.timeInMillis - baseDate.timeInMillis) / (24 * 60 * 60 * 1000)
        Int.MAX_VALUE / 2 + diff.toInt()
    }

    val pagerState = rememberPagerState(initialPage = initialPage) {
        Int.MAX_VALUE
    }
    val currentDate = remember(pagerState.currentPage) {
        val calendar = Calendar.getInstance().apply {
            time = selectedDate ?: Date()
            add(Calendar.DAY_OF_YEAR, pagerState.currentPage - initialPage)
        }
        calendar.time
    }


    val eventsForSelectedDate = currentDate.let { date ->
        val selectedCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        viewModel.events.filter { event ->
            val eventCalendar = Calendar.getInstance().apply {
                time = event.date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            selectedCalendar.timeInMillis == eventCalendar.timeInMillis
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir evento")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("es", "ES")).format(currentDate),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) {
                // Ensure the list of events is updated correctly for each page
                val eventsOnThisPage = eventsForSelectedDate // Simplified for this example, filtering is done at the top
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (eventsOnThisPage.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No hay eventos para este día",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    } else {
                        items(eventsOnThisPage) { event ->
                            EventCard(
                                event = event,
                                onOptionsClick = { expanded = event },
                                onUpdateEvent = { updatedEvent ->
                                    viewModel.updateEvent(updatedEvent)
                                },
                                onDeleteEvent = { eventId ->
                                    viewModel.deleteEvent(eventId)
                                },
                                expanded = expanded == event,
                                onDismissMenu = { expanded = null }
                            )
                        }
                    }
                }
            }
        }

        // --- Bottom Sheet Logic ---
        if (showBottomSheet) {
            ModalBottomSheet(onDismissRequest = { showBottomSheet = false }) {
                AddEventBottomSheet(
                    onAddEvent = { newEvent ->
                        viewModel.addEvent(newEvent)
                        showBottomSheet = false
                    },
                    currentPageDate = currentDate,
                    onDismiss = { showBottomSheet = false },
                    onShowQuickActions = { showQuickActions = true; showBottomSheet = false }
                )
            }
        }

        if (showQuickActions) {
            ModalBottomSheet(onDismissRequest = { showQuickActions = false }) {
                QuickActionsBottomSheet(
                    onActionSelected = { action ->
                        selectedQuickAction = action
                        showQuickActions = false
                    },
                    onDismiss = { showQuickActions = false }
                )
            }
        }

        if (selectedQuickAction != null) {
            ModalBottomSheet(onDismissRequest = { selectedQuickAction = null }) {
                QuickActionDetailsBottomSheet(
                    actionType = selectedQuickAction!!,
                    onAddEvent = { newEvent ->
                        viewModel.addEvent(newEvent)
                        selectedQuickAction = null
                    },
                    currentPageDate = currentDate,
                    onDismiss = { selectedQuickAction = null }
                )
            }
        }

        LaunchedEffect(currentDate) {
            onDateChanged(currentDate)
        }

    }
}


@Composable
fun EventCard(
    event: Event,
    onOptionsClick: () -> Unit,
    onUpdateEvent: (Event) -> Unit,
    onDeleteEvent: (String) -> Unit,
    expanded: Boolean,
    onDismissMenu: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = event.content, style = MaterialTheme.typography.bodyLarge)
                    if (event.repetition != RepetitionType.NONE) {
                        Text(text = "Repetición: ${event.repetition.name}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Text(text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(event.date), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Box {
                    IconButton(onClick = onOptionsClick) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = onDismissMenu
                    ) {
                        DropdownMenuItem(
                            text = { Text("Desactivar repetición") },
                            onClick = {
                                val updatedEvent = event.copy(repetition = RepetitionType.NONE)
                                onUpdateEvent(updatedEvent)
                                onDismissMenu()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar") },
                            onClick = {
                                onDeleteEvent(event.id)
                                onDismissMenu()
                            }
                        )
                    }
                }
            }

            when (event.type) {
                EventType.IMAGE -> {
                    event.uri?.let { uriString ->
                        ImageLoader(
                            uri = Uri.parse(uriString),
                            content = event.content,
                            onDelete = { onDeleteEvent(event.id) },
                            onEdit = { newContent ->
                                onUpdateEvent(event.copy(content = newContent))
                            }
                        )
                    }
                }
                EventType.AUDIO -> {
                    event.uri?.let { uriString ->
                        AudioPlayer(
                            uriString = uriString,
                            content = event.content,
                            onDelete = { onDeleteEvent(event.id) }
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun EditableTextContent(content: String, onUpdate: (String) -> Unit, onDelete: () -> Unit) {
    var showEditDialog by remember { mutableStateOf(false) }
    var editedText by remember { mutableStateOf(content) }

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(content, style = MaterialTheme.typography.bodyMedium)

            Row {
                IconButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Create, contentDescription = "Edit text")
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete text")
                }
            }
        }

        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Edit Text") },
                text = {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        label = { Text("Text content") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 4
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onUpdate(editedText)
                            showEditDialog = false
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showEditDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
@Composable
fun ImageLoader(uri: Uri, content: String, onDelete: () -> Unit, onEdit: (String) -> Unit) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var editedDescription by remember { mutableStateOf(content) }

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Image: $content", style = MaterialTheme.typography.bodyMedium)

            Row {
                IconButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Create, contentDescription = "Edit description")
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete image")
                }
            }
        }

        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Edit Image Description") },
                text = {
                    OutlinedTextField(
                        value = editedDescription,
                        onValueChange = { editedDescription = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onEdit(editedDescription)
                            showEditDialog = false
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showEditDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        val bitmap: Bitmap? = remember(uri) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(inputStream)?.also { inputStream?.close() }
            } catch (e: Exception) {
                null
            }
        }

        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Event image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable {
                        // Opcional: abrir imagen en vista completa
                    },
                contentScale = ContentScale.Crop
            )
        } ?: Text("Error loading image", color = MaterialTheme.colorScheme.error)
    }
}
@Composable
fun AudioPlayer(uriString: String, content: String, onDelete: () -> Unit) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val uri = Uri.parse(uriString)
            setMediaItem(MediaItem.fromUri(uri))
            prepare()

            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        duration = this@apply.duration
                    }
                    isPlaying = this@apply.isPlaying
                }

                @Deprecated("This method is deprecated in newer versions. Use onPlaybackStateChanged and isPlaying.")
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    this@apply.isPlaying
                }
            })
        }
    }

    DisposableEffect(Unit) {
        val handler = android.os.Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                if (exoPlayer.isPlaying) {
                    currentPosition = exoPlayer.currentPosition
                }
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(runnable)

        onDispose {
            exoPlayer.release()
            handler.removeCallbacks(runnable)
        }
    }

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Audio: $content", style = MaterialTheme.typography.bodyMedium)
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete audio")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    if (isPlaying) {
                        exoPlayer.pause()
                    } else {
                        exoPlayer.play()
                    }
                }
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Settings else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play"
                )
            }

            Text(
                text = "${formatTime(currentPosition)} / ${formatTime(duration)}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    exoPlayer.seekTo(0)
                    exoPlayer.pause()
                }
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Stop")
            }
        }

        Slider(
            value = currentPosition.toFloat(),
            onValueChange = { newValue ->
                exoPlayer.seekTo(newValue.toLong())
            },
            valueRange = 0f..duration.toFloat(), // Corrected syntax
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = milliseconds / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventBottomSheet(onAddEvent: (Event) -> Unit, currentPageDate: Date,onDismiss: () -> Unit, onShowQuickActions: () -> Unit) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("") }
    var showTextInput by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var selectedQuickAction: String? by remember { mutableStateOf(null) }
    var showImageSourceDialog by remember { mutableStateOf(false) }
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val audioFile by remember {
        mutableStateOf(File(context.cacheDir, "audio_${System.currentTimeMillis()}.mp3"))
    }
    val mediaRecorder = remember {
        MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                onAddEvent(Event(date = currentPageDate, type = EventType.IMAGE, content = "Image from gallery", uri = it.toString()))
            }
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                imageUri.value?.let { uri ->
                    onAddEvent(Event(date = currentPageDate, type = EventType.IMAGE, content = "Image event", uri = uri.toString()))
                }
            } else {
                Toast.makeText(context, "Image capture canceled.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val tempFile = File.createTempFile("temp_image", ".jpg", context.cacheDir)
            val tempUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
            imageUri.value = tempUri
            cameraLauncher.launch(tempUri)
        } else {
            Toast.makeText(context, "Camera permission denied.", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaRecorder.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Add New Event", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionChip(
                onClick = { showTextInput = true; showQuickActions = false },
                label = { Text("Text") }
            )
            SuggestionChip(
                onClick = {
                    showTextInput = false
                    showQuickActions = false
                    showImageSourceDialog = true
                },
                label = { Text("Image") }
            )
            SuggestionChip(
                onClick = {
                    showTextInput = false
                    showQuickActions = false
                    if (isRecording) {
                        try {
                            mediaRecorder.stop()
                            mediaRecorder.reset()
                            val audioUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", audioFile)
                            onAddEvent(Event(date = currentPageDate, type = EventType.AUDIO, content = "Audio recording", uri = audioUri.toString()))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error stopping recording", Toast.LENGTH_SHORT).show()
                        }
                        isRecording = false
                    } else {
                        try {
                            mediaRecorder.setOutputFile(audioFile.absolutePath)
                            mediaRecorder.prepare()
                            mediaRecorder.start()
                            isRecording = true
                            Toast.makeText(context, "Recording audio...", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error starting recording", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                label = { Text(if (isRecording) "Stop Audio" else "Audio") }
            )
            SuggestionChip(
                onClick = { showQuickActions = true; showTextInput = false },
                label = { Text("Acciones Rápidas") }
            )
        }

        if (showTextInput) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Enter text") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                onAddEvent(Event(date = currentPageDate, type = EventType.TEXT, content = textInput))
                textInput = ""
                showTextInput = false
            }) {
                Text("Save Text")
            }
        }

        if (showQuickActions) {
            com.example.agendafamiliar.QuickActionsBottomSheet(

                onActionSelected = { action ->
                    selectedQuickAction = action
                    showQuickActions = false
                },
                onDismiss = { showQuickActions = false } // Pasa la función de dismiss
            )
        }

        if (selectedQuickAction != null) {
            com.example.agendafamiliar.ui.QuickActionDetailsBottomSheet(
                actionType = selectedQuickAction!!,
                onAddEvent = onAddEvent,
                currentPageDate = currentPageDate,
                onDismiss = { selectedQuickAction = null }
            )
        }
    }

    // Diálogo para selección de imagen
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Seleccionar imagen") },
            text = { Text("¿Desde dónde quieres añadir la imagen?") },
            confirmButton = {
                Button(onClick = {
                    galleryLauncher.launch("image/*")
                    showImageSourceDialog = false
                }) {
                    Text("Gallery")
                }
            },
            dismissButton = {
                Button(onClick = {
                    when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                        PackageManager.PERMISSION_GRANTED -> {
                            val tempFile = File.createTempFile("temp_image", ".jpg", context.cacheDir)
                            val tempUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
                            imageUri.value = tempUri
                            cameraLauncher.launch(tempUri)
                        }
                        else -> permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                    showImageSourceDialog = false
                }) {
                    Text("Camera")
                }
            }
        )
    }
}