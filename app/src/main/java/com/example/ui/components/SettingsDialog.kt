package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.auth.findActivity
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary
import com.google.firebase.auth.FirebaseUser
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsDialog(
    currentUser: FirebaseUser?,
    isOnline: Boolean,
    pendingCount: Int,
    isSyncing: Boolean,
    lastSyncedAt: Long?,
    onSyncNow: () -> Unit,
    onSignIn: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onExportJson: ((String) -> Unit) -> Unit,
    onExportCsv: ((String) -> Unit) -> Unit,
    onImportJson: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    onImportJson(content)
                } else {
                    Toast.makeText(context, "Selected file is empty", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not read file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun shareExportFile(fileName: String, mimeType: String, content: String) {
        try {
            val exportDir = File(context.cacheDir, "exports")
            exportDir.mkdirs()
            val file = File(exportDir, fileName)
            file.writeText(content)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Crop Doctor Library Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export Crop Doctor Library"))
        } catch (e: Exception) {
            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CropSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CropGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.crop_doctor_official_logo),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Crop Doctor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CropTextPrimary
                    )
                    Text(
                        text = "Settings & Synchronization",
                        fontSize = 12.sp,
                        color = CropTextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Section 1: Account & Firebase
                Text(
                    text = "Firebase Cloud Account",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropGreenPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CropCardBorder),
                    color = CropGreenLight.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (currentUser != null) Icons.Default.AccountCircle else Icons.Default.Login,
                                contentDescription = null,
                                tint = CropGreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = currentUser?.displayName ?: (if (currentUser != null) "Cloud Account" else "Guest Mode (Local)"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CropTextPrimary
                                )
                                Text(
                                    text = currentUser?.email ?: "Sign in to synchronize across devices",
                                    fontSize = 11.sp,
                                    color = CropTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (currentUser == null) {
                            Button(
                                onClick = {
                                    val activity = context.findActivity()
                                    if (activity != null) onSignIn(activity)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_google_signin_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign In with Google", fontSize = 13.sp, color = Color.White)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CropCardBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = null,
                                    tint = CropTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out", fontSize = 13.sp, color = CropTextSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Sync Status
                Text(
                    text = "Sync Status",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropGreenPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOnline) "Network: Connected" else "Network: Offline",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isOnline) CropGreenPrimary else Color(0xFFD97706)
                        )
                        Text(
                            text = "Pending upload queue: $pendingCount items",
                            fontSize = 12.sp,
                            color = CropTextSecondary
                        )
                        if (lastSyncedAt != null) {
                            val timeStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(lastSyncedAt))
                            Text(
                                text = "Last synced: $timeStr",
                                fontSize = 11.sp,
                                color = CropTextMuted
                            )
                        }
                    }

                    Button(
                        onClick = onSyncNow,
                        enabled = !isSyncing && isOnline && currentUser != null,
                        colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync Now",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sync", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CropCardBorder)
                Spacer(modifier = Modifier.height(16.dp))

                // Section 3: Data Export & Backup
                Text(
                    text = "Backup & Data Management",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropGreenPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                SettingsActionRow(
                    icon = Icons.Default.FileUpload,
                    title = "Export Library (JSON)",
                    subtitle = "Share complete digital archive with observation logs",
                    onClick = {
                        onExportJson { json ->
                            shareExportFile("crop_doctor_library.json", "application/json", json)
                        }
                    }
                )

                SettingsActionRow(
                    icon = Icons.Default.FileDownload,
                    title = "Export Library (CSV)",
                    subtitle = "Share spreadsheet table format for reports",
                    onClick = {
                        onExportCsv { csv ->
                            shareExportFile("crop_doctor_library.csv", "text/csv", csv)
                        }
                    }
                )

                SettingsActionRow(
                    icon = Icons.Default.FileOpen,
                    title = "Import Library (JSON)",
                    subtitle = "Restore records from a JSON backup file",
                    onClick = {
                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                )

                SettingsActionRow(
                    icon = Icons.Default.DeleteSweep,
                    title = "Clear Cache",
                    subtitle = "Free temporary thumbnails and export cache",
                    onClick = {
                        context.cacheDir.deleteRecursively()
                        Toast.makeText(context, "Cache cleared successfully", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CropCardBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Crop Doctor v1.0 • Offline-First Agriculture Library",
                    fontSize = 11.sp,
                    color = CropTextMuted
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("settings_close_button")) {
                Text(text = "Done", color = CropGreenPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CropGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = CropTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = CropTextSecondary
                )
            }
        }
    }
}
