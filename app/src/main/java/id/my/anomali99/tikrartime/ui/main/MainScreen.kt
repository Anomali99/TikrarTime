package id.my.anomali99.tikrartime.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.anomali99.tikrartime.data.model.SessionData
import id.my.anomali99.tikrartime.ui.overlay.OverlayService
import id.my.anomali99.tikrartime.ui.theme.GoldAccent
import id.my.anomali99.tikrartime.util.ShareUtils

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val history by viewModel.history.collectAsState()
    val stats by viewModel.stats.collectAsState()
    var sessionToEdit by remember { mutableStateOf<SessionData?>(null) }

    if (sessionToEdit != null) {
        EditSessionDialog(
            session = sessionToEdit!!,
            onDismiss = { sessionToEdit = null },
            onDelete = { session ->
                viewModel.deleteSession(session)
                sessionToEdit = null
                Toast.makeText(context, "Sesi dihapus", Toast.LENGTH_SHORT).show()
            },
            onSave = { session, newNote ->
                viewModel.updateSessionNote(session, newNote)
                sessionToEdit = null
                Toast.makeText(context, "Catatan diperbarui", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text("Assalamu'alaikum,", color = Color.White.copy(0.8f), fontSize = 14.sp)
                        Text("TikrarTime", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { ShareUtils.shareAchievementImage(context, stats.totalPoints, stats.streakDays) },
                        modifier = Modifier
                            .background(Color.White.copy(0.2f), RoundedCornerShape(12.dp))
                            .size(40.dp)
                    ) {
                        Icon(Icons.Default.Share, "Share", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatCard("Total Poin", "${stats.totalPoints} XP", Icons.Default.Star)
                    Spacer(modifier = Modifier.width(12.dp))
                    StatCard("Streak", "${stats.streakDays} Hari", Icons.Default.DateRange)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-28).dp)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { checkOverlayPermissionAndStart(context) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(56.dp).fillMaxWidth(),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Text("MULAI TIKRAR", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        Text(
            text = "Riwayat Aktivitas",
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(0.7f),
            fontSize = 18.sp
        )
        Text(
            text = "(Tekan tahan untuk mengedit/menghapus)",
            modifier = Modifier.padding(horizontal = 24.dp).offset(y = (-4).dp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(0.4f)
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(history) { session ->
                HistoryItem(
                    session = session,
                    onLongClick = { sessionToEdit = session }
                )
            }
        }
    }
}

@Composable
fun EditSessionDialog(
    session: SessionData,
    onDismiss: () -> Unit,
    onDelete: (SessionData) -> Unit,
    onSave: (SessionData, String) -> Unit
) {
    var noteText by remember { mutableStateOf(session.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Aktivitas") },
        text = {
            Column {
                Text("Tanggal: ${session.date}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Catatan Hafalan") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(session, noteText) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDelete(session) }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryItem(
    session: SessionData,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "press_scale"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = { },
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (session.note.isNotEmpty()) {
                    Text(
                        text = "\"${session.note}\"",
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "Sesi Hafalan",
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${session.durationSeconds / 60} min",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "+${session.getPoints()} XP",
                    fontSize = 12.sp,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector) {
    Column(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(16.dp)
            .width(150.dp)
    ) {
        Icon(icon, null, tint = GoldAccent, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

private fun checkOverlayPermissionAndStart(context: Context) {
    if (!Settings.canDrawOverlays(context)) {
        Toast.makeText(context, "Mohon izinkan 'Display over other apps' dulu ya", Toast.LENGTH_LONG).show()
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    } else {
        val intent = Intent(context, OverlayService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
}