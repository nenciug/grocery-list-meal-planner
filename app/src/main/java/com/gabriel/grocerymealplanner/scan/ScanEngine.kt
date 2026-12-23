package com.gabriel.grocerymealplanner.scan

import android.content.Context
import android.net.Uri
import com.gabriel.grocerymealplanner.data.CatalogProduct
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Scanare 100% pe dispozitiv cu ML Kit (modele incluse in APK / "bundled"):
 *  - Text Recognition v2 (com.google.mlkit:text-recognition:16.0.1): bonuri + data expirare
 *  - Barcode Scanning (com.google.mlkit:barcode-scanning:17.3.0): coduri de bare
 *  - Image Labeling (com.google.mlkit:image-labeling:17.0.9): poza frigider
 *  - Object Detection (com.google.mlkit:object-detection:17.0.2): poza frigider
 *
 * Gratuit, offline, fara chei API, fara server: poza nu paraseste telefonul.
 * Gemini Nano NU e inclus: API-ul GenAI e beta si doar pe telefoane flagship noi;
 * ramane pas viitor cu verificare de disponibilitate (vezi README).
 */
object ScanEngine {

    /** Citeste liniile de text dintr-o poza, in ordinea citita. */
    suspend fun scanTextLines(context: Context, uri: Uri): List<String> {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val text = suspendCancellableCoroutine<com.google.mlkit.vision.text.Text> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
                    .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
            }
            val lines = mutableListOf<String>()
            for (block in text.textBlocks) {
                for (line in block.lines) {
                    val t = line.text.trim()
                    if (t.isNotEmpty()) lines.add(t)
                }
            }
            if (lines.isEmpty() && text.text.isNotBlank()) {
                lines.addAll(text.text.lines().map { it.trim() }.filter { it.isNotEmpty() })
            }
            return lines
        } finally {
            recognizer.close()
        }
    }

    /** Citeste textul dintr-o poza (bon) si il parseaza in produse + total. */
    suspend fun scanReceipt(
        context: Context,
        uri: Uri,
        extraProducts: List<CatalogProduct> = emptyList()
    ): ReceiptResult {
        val lines = scanTextLines(context, uri)
        return ReceiptParser.parseLines(lines, extraProducts)
    }

    /** Candidati pentru data de expirare, din poza ambalajului. */
    suspend fun scanExpiry(context: Context, uri: Uri): List<ExpiryParser.Candidate> {
        val lines = scanTextLines(context, uri)
        return ExpiryParser.parse(lines)
    }

    /** Reteta fotografiata -> titlu/ingrediente/pasi (revizuire obligatorie in UI). */
    suspend fun scanRecipePhoto(
        context: Context,
        uri: Uri,
        extraProducts: List<CatalogProduct> = emptyList()
    ): RecipePhotoParser.ParsedRecipe {
        val lines = scanTextLines(context, uri)
        return RecipePhotoParser.parse(lines, extraProducts)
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

    /**
     * Poza frigiderului -> propuneri de produse (etichete ML Kit mapate pe catalog).
     * Recunoasterea e imperfecta: rezultatul trece obligatoriu prin revizuire.
     */
    suspend fun scanFridgePhoto(
        context: Context,
        uri: Uri
    ): List<FridgeLabels.Proposal> {
        val image = InputImage.fromFilePath(context, uri)
        val labels = mutableListOf<Pair<String, Float>>()

        val labeler = ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.35f)
                .build()
        )
        try {
            val found = suspendCancellableCoroutine<List<com.google.mlkit.vision.label.ImageLabel>> { cont ->
                labeler.process(image)
                    .addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
                    .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
            }
            for (label in found) labels.add(label.text to label.confidence)
        } finally {
            labeler.close()
        }

        // Detectie de obiecte cu clasificare: etichete grosiere, dar prinde mai multe
        // produse din aceeasi poza. Esec aici nu trebuie sa strice etichetele de mai sus.
        val detector = ObjectDetection.getClient(
            ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                .enableMultipleObjects()
                .enableClassification()
                .build()
        )
        try {
            val objects = suspendCancellableCoroutine<List<com.google.mlkit.vision.objects.DetectedObject>> { cont ->
                detector.process(image)
                    .addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
                    .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
            }
            for (obj in objects) {
                for (label in obj.labels) {
                    labels.add(label.text to label.confidence)
                }
            }
        } catch (e: Exception) {
            // Pastram doar etichetele de imagine.
        } finally {
            detector.close()
        }

        val fromLabels = FridgeLabels.proposals(labels)

        // OCR pe ambalaje: textul de pe produse (nume/marca) potrivit cu
        // catalogul prinde ce etichetele vizuale rateaza. Esec OCR nu strica
        // propunerile vizuale.
        val fromText = try {
            FridgeLabels.proposalsFromText(scanTextLines(context, uri))
        } catch (e: Exception) {
            emptyList()
        }

        val merged = LinkedHashMap<String, FridgeLabels.Proposal>()
        for (proposal in fromLabels + fromText) {
            val existing = merged[proposal.productName]
            if (existing == null || proposal.confidence > existing.confidence) {
                merged[proposal.productName] = proposal
            }
        }
        return merged.values.sortedByDescending { it.confidence }
    }
}
