package com.launcherfay.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.launcherfay.app.model.AppLink
import com.launcherfay.app.model.InstalledApp
import com.launcherfay.app.model.Space
import com.launcherfay.app.model.phantom
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable

@Composable
fun SpaceEditorDialog(
    initialSpace: Space?,
    installedApps: List<InstalledApp>,
    appInstalledByPackage: Map<String, Boolean> = emptyMap(),
    onSave: (name: String, apps: List<AppLink>) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditMode = initialSpace != null
    var spaceName by remember(initialSpace) { mutableStateOf(initialSpace?.name.orEmpty()) }
    var searchQuery by remember { mutableStateOf("") }

    val selectedPackages = remember(initialSpace) {
        mutableStateMapOf<String, Boolean>().apply {
            initialSpace?.apps?.forEach { put(it.packageName, true) }
        }
    }

    val installedPackageNames = installedApps.map { it.packageName }.toSet()

    val phantomApps = remember(initialSpace) {
        initialSpace?.apps?.filter { it.packageName !in installedPackageNames }?.map { link ->
            phantom(packageName = link.packageName, label = link.launchIntent.ifBlank { link.packageName })
        } ?: emptyList()
    }

    val allApps = remember(installedApps, phantomApps) {
        installedApps + phantomApps
    }

    val filteredApps = remember(allApps, searchQuery) {
        val query = searchQuery.trim().lowercase()
        if (query.isEmpty()) {
            allApps
        } else {
            allApps.filter {
                it.label.lowercase().contains(query) ||
                    it.packageName.lowercase().contains(query)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (isEditMode) "Edit space" else "New space")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = spaceName,
                    onValueChange = { spaceName = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search apps") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Selected: ${selectedPackages.count { it.value }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (filteredApps.isEmpty()) {
                    Text(
                        text = "No apps found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val checked = selectedPackages[app.packageName] == true
                            val isInstalled = appInstalledByPackage[app.packageName] == true
                            val context = LocalContext.current
                            val icon = remember(context, app.packageName) {
                                loadAppIconToBitmap(context, app.packageName)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) {
                                            selectedPackages.remove(app.packageName)
                                        } else {
                                            selectedPackages[app.packageName] = true
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            selectedPackages[app.packageName] = true
                                        } else {
                                            selectedPackages.remove(app.packageName)
                                        }
                                    }
                                )
                                if (isInstalled) {
                                    icon?.let { imageBitmap ->
                                        Image(
                                            bitmap = imageBitmap,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.size(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⬇",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (isInstalled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isInstalled) app.packageName else "Not installed: ${app.packageName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isInstalled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = spaceName.isNotBlank(),
                onClick = {
                    val labelByPackage = installedApps.associateBy { it.packageName }
                    val existingByPackage = initialSpace?.apps?.associateBy { it.packageName }.orEmpty()
                    val selectedLinks = selectedPackages.entries
                        .filter { it.value }
                        .map { (pkg, _) ->
                            val existing = existingByPackage[pkg]
                            val label = labelByPackage[pkg]?.label ?: existing?.launchIntent ?: pkg
                            AppLink(
                                packageName = pkg,
                                launchIntent = label,
                                icon = existing?.icon,
                                enabled = true
                            )
                        }
                    onSave(spaceName.trim(), selectedLinks)
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun DeleteSpaceDialog(
    spaceName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete space?") },
        text = { Text("Space «$spaceName» will be deleted.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Удалить", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

private fun loadAppIconToBitmap(context: android.content.Context, packageName: String): ImageBitmap? {
    return try {
        val drawable: Drawable = context.packageManager.getApplicationIcon(packageName)
        val width = drawable.intrinsicWidth.coerceAtLeast(1)
        val height = drawable.intrinsicHeight.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
