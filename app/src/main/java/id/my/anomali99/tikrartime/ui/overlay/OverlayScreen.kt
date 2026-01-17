package id.my.anomali99.tikrartime.ui.overlay

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.anomali99.tikrartime.ui.theme.GoldAccent
import id.my.anomali99.tikrartime.ui.theme.GreenPrimary

enum class OverlayMode {
    MINI,
    MENU,
    FORM,
    TIMER_SETUP
}

@Composable
fun OverlayScreen(
    viewModel: OverlayViewModel,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit,
    onToggleInputMode: (Boolean) -> Unit
) {
    var currentMode by remember { mutableStateOf(OverlayMode.MINI) }

    LaunchedEffect(currentMode) {
        onToggleInputMode(currentMode == OverlayMode.FORM || currentMode == OverlayMode.TIMER_SETUP)
    }

    var noteText by remember { mutableStateOf("") }

    val timeSeconds = viewModel.timeSeconds
    val isRunning = viewModel.isTimerRunning
    val tikrarCount = viewModel.tikrarCount
    val isFocusMode = viewModel.isFocusMode
    val isRightSide = viewModel.isRightSide
    val isTimeUp = viewModel.isTimeUp
    val timerMode = viewModel.timerMode
    val elapsedSeconds = viewModel.elapsedSeconds

    val formattedTime = remember(timeSeconds) {
        val m = timeSeconds / 60
        val s = timeSeconds % 60
        "%02d:%02d".format(m, s)
    }

    val formattedElapsed = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        "%02d:%02d".format(m, s)
    }

    val infiniteTransition = rememberInfiniteTransition()
    val blinkScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isTimeUp) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkScale"
    )
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isTimeUp) 0.5f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkAlpha"
    )

    val bubbleColor = if (isTimeUp) Color.Red else GreenPrimary

    Box(
        modifier = Modifier
            .padding(12.dp)
            .wrapContentSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { onDragEnd() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                )
            }
    ) {
        when (currentMode) {
            OverlayMode.MINI -> {
                MainTimerBubble(
                    timeText = formattedTime,
                    backgroundColor = bubbleColor,
                    scale = blinkScale,
                    alpha = blinkAlpha,
                    onClick = { currentMode = OverlayMode.MENU }
                )
            }
            OverlayMode.MENU -> {
                VerticalMenu(
                    timeText = formattedTime,
                    tikrarCount = tikrarCount,
                    isRunning = isRunning,
                    isFocusMode = isFocusMode,
                    isRightSide = isRightSide,
                    isTimeUp = isTimeUp,
                    timerMode = timerMode,
                    bubbleColor = bubbleColor,
                    blinkScale = blinkScale,
                    blinkAlpha = blinkAlpha,
                    elapsedSeconds = elapsedSeconds,
                    onToggleTimer = { viewModel.toggleTimer() },
                    onTikrarInc = { viewModel.incrementTikrar() },
                    onTikrarDec = { viewModel.decrementTikrar() },
                    onToggleFocus = { viewModel.toggleFocusMode() },
                    onSetupTimer = { currentMode = OverlayMode.TIMER_SETUP },
                    onAddTime = { viewModel.addTime(60) },
                    onStop = {
                        if (isRunning) viewModel.toggleTimer()
                        currentMode = OverlayMode.FORM
                    },
                    onCloseService = { onClose() },
                    onCollapse = { currentMode = OverlayMode.MINI }
                )
            }
            OverlayMode.TIMER_SETUP -> {
                TimerSetup(
                    onStartTimer = { minutes ->
                        viewModel.setCountdownDuration(minutes)
                        viewModel.toggleTimer()
                        currentMode = OverlayMode.MINI
                    },
                    onCancel = { currentMode = OverlayMode.MENU },
                    onSwitchToStopwatch = {
                        viewModel.switchToStopwatch()
                        currentMode = OverlayMode.MENU
                    }
                )
            }
            OverlayMode.FORM -> {
                NoteForm(
                    timeText = formattedElapsed,
                    tikrarCount = tikrarCount,
                    noteText = noteText,
                    onNoteChange = { noteText = it },
                    onSave = {
                        viewModel.saveSession(noteText)
                        noteText = ""
                        onClose()
                    },
                    onDiscard = {
                        viewModel.resetState()
                        onClose()
                    },
                    onBackToMenu = {
                        currentMode = OverlayMode.MENU
                    }
                )
            }
        }
    }
}

@Composable
fun MainTimerBubble(
    timeText: String,
    backgroundColor: Color,
    scale: Float = 1f,
    alpha: Float = 1f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(65.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .background(backgroundColor, CircleShape)
            .clip(CircleShape)
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        CircularProgressIndicator(
            progress = 1f,
            color = GoldAccent,
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 3.dp
        )
        Text(
            text = timeText,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun VerticalMenu(
    timeText: String,
    tikrarCount: Int,
    isRunning: Boolean,
    isFocusMode: Boolean,
    isRightSide: Boolean,
    isTimeUp: Boolean,
    timerMode: TimerMode,
    bubbleColor: Color,
    blinkScale: Float,
    blinkAlpha: Float,
    elapsedSeconds: Long,
    onToggleTimer: () -> Unit,
    onTikrarInc: () -> Unit,
    onTikrarDec: () -> Unit,
    onToggleFocus: () -> Unit,
    onSetupTimer: () -> Unit,
    onAddTime: () -> Unit,
    onStop: () -> Unit,
    onCloseService: () -> Unit,
    onCollapse: () -> Unit
) {
    val alignment = if (isRightSide) Alignment.End else Alignment.Start

    Column(
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(45.dp)
                .background(Color(0xFF004D40).copy(alpha = 0.95f), RoundedCornerShape(25.dp))
                .padding(horizontal = 2.dp)
        ) {
            IconButton(onClick = onTikrarDec, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Remove, null, tint = Color.White)
            }
            Text(
                text = "$tikrarCount",
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(onClick = onTikrarInc, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }

        MainTimerBubble(
            timeText = timeText,
            backgroundColor = bubbleColor,
            scale = blinkScale,
            alpha = blinkAlpha,
            onClick = onCollapse
        )

        if (isTimeUp) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(GoldAccent)
                    .clickable { onAddTime() }
            ) {
                Text("+1m", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
            }
        }

        if (!isRunning && !isTimeUp) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { onSetupTimer() }
            ) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = "Set Timer",
                    tint = GreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (isFocusMode) Color(0xFFD32F2F) else Color.White)
                .clickable { onToggleFocus() }
        ) {
            Icon(
                imageVector = if (isFocusMode) Icons.Default.NotificationsOff else Icons.Default.Notifications,
                contentDescription = "Fokus",
                tint = if (isFocusMode) Color.White else GreenPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onToggleTimer() }
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = GreenPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        if (elapsedSeconds == 0L && !isRunning) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
                    .clickable { onCloseService() }
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Tutup",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD32F2F))
                    .clickable { onStop() }
            ) {
                Icon(
                    Icons.Default.Stop,
                    contentDescription = "Stop & Simpan",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun TimerSetup(
    onStartTimer: (Int) -> Unit,
    onCancel: () -> Unit,
    onSwitchToStopwatch: () -> Unit
) {
    var isCustomMode by remember { mutableStateOf(false) }
    var customTimeText by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GreenPrimary),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.width(220.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Set Timer", color = GoldAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            if (isCustomMode) {
                OutlinedTextField(
                    value = customTimeText,
                    onValueChange = { if (it.all { char -> char.isDigit() }) customTimeText = it },
                    placeholder = { Text("Menit", color = Color.White.copy(0.5f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(0.5f),
                        cursorColor = GoldAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val minutes = customTimeText.toIntOrNull() ?: 0
                        if (minutes > 0) onStartTimer(minutes)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mulai", color = Color.Black)
                }
            } else {
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    TimerChip(10, onStartTimer)
                    TimerChip(20, onStartTimer)
                    TimerChip(30, onStartTimer)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    TimerChip(45, onStartTimer)
                    TimerChip(60, onStartTimer)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                            .clickable { isCustomMode = true }
                    ) {
                        Icon(Icons.Default.Edit, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onSwitchToStopwatch) {
                Text("Gunakan Stopwatch Biasa", color = Color.White.copy(0.8f), fontSize = 12.sp)
            }
            TextButton(onClick = onCancel) {
                Text("Batal", color = Color.Red.copy(0.8f))
            }
        }
    }
}

@Composable
fun TimerChip(minutes: Int, onClick: (Int) -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(0.1f))
            .clickable { onClick(minutes) }
    ) {
        Text("$minutes", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NoteForm(
    timeText: String,
    tikrarCount: Int,
    noteText: String,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GreenPrimary),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.width(280.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Sesi Selesai", color = GoldAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeText, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Total Waktu", color = Color.White.copy(0.7f), fontSize = 10.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$tikrarCount", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Tikrar", color = Color.White.copy(0.7f), fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BasicTextField(
                value = noteText,
                onValueChange = onNoteChange,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color.Black.copy(0.2f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                cursorBrush = SolidColor(GoldAccent),
                decorationBox = { innerTextField ->
                    if (noteText.isEmpty()) {
                        Text("Tulis surat/ayat yang dihafal...", color = Color.White.copy(0.5f), fontSize = 12.sp)
                    }
                    innerTextField()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDiscard) {
                    Text("Buang", color = Color.Red.copy(0.8f))
                }

                Row {
                    TextButton(onClick = onBackToMenu) {
                        Text("Batal", color = Color.White.copy(0.7f))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                    ) {
                        Text("SIMPAN", color = Color.Black)
                    }
                }
            }
        }
    }
}