package com.gabriel.grocerymealplanner.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

/**
 * Alegere poza reutilizabila: camera (TakePicture + FileProvider, rezolutie intreaga)
 * sau galerie (Photo Picker). Permisiunea CAMERA e ceruta la folosire, cu explicatie;
 * la refuz ramane galeria. Poza nu paraseste telefonul.
 *
 * Folosire: val pickImage = rememberImagePicker(lang, title, explanation) { uri -> ... }
 * apoi pickImage() deschide dialogul de sursa.
 */
@Composable
fun rememberImagePicker(
    lang: String,
    title: String,
    explanation: String,
    onImage: (Uri) -> Unit
): () -> Unit {
    val context = LocalContext.current
    var showSource by remember { mutableStateOf(false) }
    var showPermissionExplain by remember { mutableStateOf(false) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Unele surse nu permit permisiune persistenta; poza merge in sesiune.
            }
            onImage(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraUri
        if (success && uri != null) onImage(uri)
    }

    fun launchCamera() {
        try {
            val dir = File(context.cacheDir, "scan").apply { mkdirs() }
            val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context, context.packageName + ".fileprovider", file
            )
            cameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            errorMessage = tr(
                lang,
                "Camera nu a putut fi deschisă. Poți alege o poză din galerie.",
                "The camera could not be opened. You can pick a photo from the gallery."
            )
            showSource = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else {
            errorMessage = tr(
                lang,
                "Fără permisiunea de cameră nu pot fotografia, dar poți alege o poză din galerie.",
                "Without camera permission I cannot take a photo, but you can pick one from the gallery."
            )
            showSource = true
        }
    }

    fun chooseCamera() {
        showSource = false
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else showPermissionExplain = true
    }

    fun chooseGallery() {
        showSource = false
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    if (showSource) {
        AlertDialog(
            onDismissRequest = { showSource = false },
            title = { Text(title) },
            text = { Text(explanation) },
            confirmButton = {
                Button(onClick = { chooseCamera() }) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Cameră", "Camera"))
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { chooseGallery() }) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "Galerie", "Gallery"))
                    }
                    TextButton(onClick = { showSource = false }) {
                        Text(tr(lang, "Renunță", "Cancel"))
                    }
                }
            }
        )
    }

    if (showPermissionExplain) {
        AlertDialog(
            onDismissRequest = { showPermissionExplain = false },
            title = { Text(tr(lang, "📷 Permisiune cameră", "📷 Camera permission")) },
            text = {
                Text(
                    tr(
                        lang,
                        "Camera e folosită doar pentru poza cerută de tine. Poza rămâne pe telefonul tău și e citită local, fără internet.",
                        "The camera is only used for the photo you asked for. The photo stays on your phone and is read locally, without internet."
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionExplain = false
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }) { Text(tr(lang, "Permite camera", "Allow camera")) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showPermissionExplain = false
                        chooseGallery()
                    }) { Text(tr(lang, "Folosesc galeria", "Use gallery")) }
                    TextButton(onClick = { showPermissionExplain = false }) {
                        Text(tr(lang, "Renunță", "Cancel"))
                    }
                }
            }
        )
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(title) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text(tr(lang, "Am înțeles", "Got it"))
                }
            }
        )
    }

    return { showSource = true }
}
