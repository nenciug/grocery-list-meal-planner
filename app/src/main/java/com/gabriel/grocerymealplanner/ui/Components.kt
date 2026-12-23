package com.gabriel.grocerymealplanner.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gabriel.grocerymealplanner.model.displayQty
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.qtyStep
import com.gabriel.grocerymealplanner.model.unitLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Texte principale RO/EN. Restul interfetei este in romana (vezi README). */
data class Strings(
    val lists: String, val fridge: String, val menus: String, val recipes: String, val more: String,
    val total: String, val bought: String, val remaining: String, val budget: String
)

fun strings(lang: String): Strings = if (lang == "EN") Strings(
    lists = "Lists", fridge = "Fridge", menus = "Menus", recipes = "Recipes", more = "More",
    total = "Total", bought = "Bought", remaining = "Remaining", budget = "Budget"
) else Strings(
    lists = "Liste", fridge = "Frigider", menus = "Meniuri", recipes = "Rețete", more = "Mai mult",
    total = "Total", bought = "Cumpărat", remaining = "Rămas", budget = "Buget"
)

private val tileColors = listOf(
    Color(0xFFFFE8CC), Color(0xFFE3F2E1), Color(0xFFFFE0E0), Color(0xFFE0F2F1),
    Color(0xFFFFF3C4), Color(0xFFE8EAF6), Color(0xFFFCE4EC), Color(0xFFE0F7FA)
)

fun tileColor(seed: String): Color {
    var h = 0
    for (c in seed) h = h * 31 + c.code
    return tileColors[Math.abs(h) % tileColors.size]
}

@Composable
fun EmojiTile(emoji: String, seed: String, size: Int = 52) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(tileColor(seed)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (size * 0.52f).sp)
    }
}

/**
 * Pictograma produsului: poza utilizatorului daca exista, altfel emoji pe fundal colorat
 * (emoji-ul vine din produs sau din categoria lui, consistent in toata aplicatia).
 */
@Composable
fun ProductTile(emoji: String, seed: String, photoUri: String?, size: Int = 52) {
    if (photoUri != null) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tileColor(seed)),
            contentAlignment = Alignment.Center
        ) {
            PhotoImage(uriString = photoUri)
        }
    } else {
        EmojiTile(emoji = emoji, seed = seed, size = size)
    }
}

@Composable
fun QtyStepper(
    qty: Double,
    unit: String,
    onChange: (Double) -> Unit,
    lang: String = "RO",
    imperial: Boolean = false
) {
    val step = qtyStep(unit, imperial)
    val (shownQty, shownUnit) = displayQty(qty, unit, imperial)
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange((qty - step).coerceAtLeast(0.0)) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Remove, contentDescription = "Scade cantitatea")
            }
            Text(
                text = "${formatQty(kotlin.math.round(shownQty * 100) / 100)} ${unitLabel(shownUnit, lang, imperial)}",
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            IconButton(onClick = { onChange(qty + step) }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Crește cantitatea")
            }
        }
    }
}

@Composable
fun ChipLabel(text: String, container: Color, content: Color) {
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private val recipeGradients = listOf(
    listOf(Color(0xFFFFB74D), Color(0xFFF57C00)),
    listOf(Color(0xFF81C784), Color(0xFF2E7D32)),
    listOf(Color(0xFFEF9A9A), Color(0xFFC62828)),
    listOf(Color(0xFFFFD54F), Color(0xFFFF8F00)),
    listOf(Color(0xFF4DB6AC), Color(0xFF00695C)),
    listOf(Color(0xFFBA68C8), Color(0xFF6A1B9A))
)

/** Antet vizual pentru reteta: poza utilizatorului sau gradient cald + emoji mare. */
@Composable
fun RecipeHeader(emoji: String, seed: String, photoUri: String?, height: Int = 150) {
    var h = 0
    for (c in seed) h = h * 31 + c.code
    val colors = recipeGradients[Math.abs(h) % recipeGradients.size]
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        if (photoUri != null) {
            PhotoImage(uriString = photoUri)
        } else {
            // cerc decorativ + emoji mare
            Box(
                modifier = Modifier
                    .size((height * 0.72f).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = (height * 0.42f).sp)
            }
        }
    }
}

@Composable
fun PhotoImage(uriString: String) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(initialValue = null, uriString) {
        value = withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            } catch (e: Exception) {
                null
            }
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Poză",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = text, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(8.dp))
    }
}
