package com.gabriel.grocerymealplanner.scan

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Scanare 100% pe dispozitiv cu ML Kit (modele incluse in APK / "bundled"):
 *  - Text Recognition v2 (com.google.mlkit:text-recognition:16.0.1) pentru bonuri
 *  - Barcode Scanning (com.google.mlkit:barcode-scanning:17.3.0) pentru coduri de bare
 *
 * Gratuit, offline, fara chei API, fara server: poza nu paraseste telefonul.
 */
object ScanEngine {

    /** Citeste textul dintr-o poza (bon) si il parseaza in produse + total. */
    suspend fun scanReceipt(context: Context, uri: Uri): ReceiptResult {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val text = suspendCancellableCoroutine<com.google.mlkit.vision.text.Text> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
                    .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
            }
            // Pastram liniile in ordinea citita (blocuri -> linii), important pentru parser.
            val lines = mutableListOf<String>()
            for (block in text.textBlocks) {
                for (line in block.lines) {
                    val t = line.text.trim()
                    if (t.isNotEmpty()) lines.add(t)
                }
            }
            return if (lines.isNotEmpty()) ReceiptParser.parseLines(lines)
            else ReceiptParser.parse(text.text)
        } finally {
            recognizer.close()
        }
    }

    /** Intoarce codul de bare gasit in poza (EAN/UPC/QR etc.) sau null. */
    suspend fun scanBarcode(context: Context, uri: Uri): String? {
        val image = InputImage.fromFilePath(context, uri)
        val scanner = BarcodeScanning.getClient()
        try {
            val barcodes: List<Barcode> = suspendCancellableCoroutine { cont ->
                scanner.process(image)
                    .addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
                    .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
            }
            return barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.trim()
        } finally {
            scanner.close()
        }
    }
}
