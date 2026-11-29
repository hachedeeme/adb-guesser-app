package com.hachedeeme.adb_guesser_app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hachedeeme.adb_guesser_app.data.PackRepository
import com.hachedeeme.adb_guesser_app.domain.AnswerMatcher
import com.hachedeeme.adb_guesser_app.domain.Pack
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Status { PLAYING, CORRECT, REVEALED }

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by produceState<Result<Pack>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching { PackRepository.load(context) }
        }
    }

    when (val result = state) {
        null -> CenteredMessage("Cargando...", modifier)
        else -> result.fold(
            onSuccess = { pack ->
                if (pack.cards.isEmpty()) {
                    CenteredMessage("El pack no tiene cartas.", modifier)
                } else {
                    Game(pack, modifier)
                }
            },
            onFailure = { error ->
                CenteredMessage(error.message ?: "No se pudo cargar el pack", modifier)
            },
        )
    }
}

@Composable
private fun Game(pack: Pack, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current

    fun openSource(link: String) {
        try {
            uriHandler.openUri(link)
        } catch (_: IllegalArgumentException) {
            // El teléfono no tiene ninguna app que pueda abrir el link
        }
    }

    val seed = rememberSaveable { Random.nextLong() }
    val deck = remember(pack.cards, seed) { pack.cards.shuffled(Random(seed)) }
    val matcher = remember(deck) { AnswerMatcher(deck) }

    var index by rememberSaveable { mutableIntStateOf(0) }
    var guess by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(Status.PLAYING) }
    var wrong by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var played by rememberSaveable { mutableIntStateOf(0) }
    var zoomedPath by rememberSaveable { mutableStateOf<String?>(null) }

    val current = deck[index % deck.size]

    fun resetRound() {
        guess = ""
        status = Status.PLAYING
        wrong = false
        zoomedPath = null
    }

    fun check() {
        if (status != Status.PLAYING || guess.isBlank()) return
        if (matcher.isCorrect(guess, current)) {
            status = Status.CORRECT
            score++
            played++
            wrong = false
        } else {
            wrong = true
        }
    }

    fun giveUp() {
        status = Status.REVEALED
        played++
        wrong = false
    }

    fun next() {
        index = (index + 1) % deck.size
        resetRound()
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp).imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Aciertos: $score / $played",
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            current.images.forEach { path ->
                val assetPath = PackRepository.imageAssetPath(path)
                AssetImage(
                    path = assetPath,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { zoomedPath = assetPath },
                )
            }
        }

        if (status == Status.PLAYING) {
            OutlinedTextField(
                value = guess,
                onValueChange = {
                    guess = it
                    wrong = false
                },
                label = { Text(pack.prompt) },
                singleLine = true,
                isError = wrong,
                supportingText = { if (wrong) Text("Incorrecto, probá de nuevo") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { check() }),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                OutlinedButton(onClick = { giveUp() }) { Text("Rendirme") }
                Button(onClick = { check() }) { Text("Comprobar") }
            }
        } else {
            Text(
                text = if (status == Status.CORRECT) "¡Correcto!" else "Era:",
                style = MaterialTheme.typography.titleMedium,
            )
            val source = current.source
            Text(
                text = current.answer,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = if (source != null) TextDecoration.Underline else null,
                modifier = if (source != null) {
                    Modifier.clickable { openSource(source) }
                } else {
                    Modifier
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(onClick = { next() }) { Text("Siguiente") }
            }
        }
    }

    val zoomed = zoomedPath
    if (zoomed != null) {
        ZoomableImageDialog(path = zoomed, onDismiss = { zoomedPath = null })
    }
}

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun rememberAssetBitmap(path: String): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            context.assets.open(path).use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        }
    }
    return bitmap
}

@Composable
private fun AssetImage(path: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bitmap = rememberAssetBitmap(path)
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = "Imagen",
            modifier = modifier.clickable(onClick = onClick),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun ZoomableImageDialog(path: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clipToBounds(),
        ) {
            val bitmap = rememberAssetBitmap(path)
            if (bitmap != null) {
                ZoomableImage(bitmap = bitmap, onDismiss = onDismiss)
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(8.dp),
            ) {
                Text("Cerrar", color = Color.White)
            }
        }
    }
}

@Composable
private fun ZoomableImage(bitmap: ImageBitmap, onDismiss: () -> Unit) {
    var scale by remember { mutableFloatStateOf(MinZoom) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Image(
        bitmap = bitmap,
        contentDescription = "Imagen ampliada",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                coroutineScope {
                    launch {
                        detectTapGestures(
                            onDoubleTap = {
                                if (isAtRest(scale)) {
                                    scale = DoubleTapZoom
                                    offset = Offset.Zero
                                } else {
                                    scale = MinZoom
                                    offset = Offset.Zero
                                }
                            },
                            onTap = {
                                if (isAtRest(scale)) onDismiss()
                            },
                        )
                    }
                    launch {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(MinZoom, MaxZoom)
                            if (isAtRest(newScale)) {
                                scale = MinZoom
                                offset = Offset.Zero
                            } else {
                                scale = newScale
                                offset = clampOffset(offset + pan, newScale, size)
                            }
                        }
                    }
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
    )
}

private const val MinZoom = 1f
private const val MaxZoom = 5f
private const val DoubleTapZoom = 2.5f

private fun isAtRest(scale: Float) = scale <= MinZoom + 0.01f

private fun clampOffset(offset: Offset, scale: Float, size: IntSize): Offset {
    val maxX = size.width * (scale - 1f) / 2f
    val maxY = size.height * (scale - 1f) / 2f
    return Offset(
        x = offset.x.coerceIn(-maxX, maxX),
        y = offset.y.coerceIn(-maxY, maxY),
    )
}
