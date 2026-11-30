package com.hachedeeme.adb_guesser_app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hachedeeme.adb_guesser_app.data.PackRepository
import com.hachedeeme.adb_guesser_app.domain.AnswerMatcher
import com.hachedeeme.adb_guesser_app.domain.Catalog
import com.hachedeeme.adb_guesser_app.domain.Franchise
import com.hachedeeme.adb_guesser_app.domain.Mode
import com.hachedeeme.adb_guesser_app.domain.NamePattern
import com.hachedeeme.adb_guesser_app.domain.Pack
import com.hachedeeme.adb_guesser_app.ui.theme.Cream
import com.hachedeeme.adb_guesser_app.ui.theme.CreamHint
import com.hachedeeme.adb_guesser_app.ui.theme.GiveUpBlue
import com.hachedeeme.adb_guesser_app.ui.theme.Gold
import com.hachedeeme.adb_guesser_app.ui.theme.GoldInk
import com.hachedeeme.adb_guesser_app.ui.theme.HitGreen
import com.hachedeeme.adb_guesser_app.ui.theme.MissRed
import com.hachedeeme.adb_guesser_app.ui.theme.OnSea
import com.hachedeeme.adb_guesser_app.ui.theme.Parchment
import com.hachedeeme.adb_guesser_app.ui.theme.ParchmentInk
import com.hachedeeme.adb_guesser_app.ui.theme.ScorePill
import com.hachedeeme.adb_guesser_app.ui.theme.SeaBottom
import com.hachedeeme.adb_guesser_app.ui.theme.SeaMid
import com.hachedeeme.adb_guesser_app.ui.theme.SeaTop
import com.hachedeeme.adb_guesser_app.ui.theme.WaveCrest
import com.hachedeeme.adb_guesser_app.ui.theme.WaveDeep
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Status { PLAYING, CORRECT, REVEALED }

private enum class FieldError { NONE, EMPTY, WRONG }

private enum class PickerStep { FRANCHISE, MODE, PLAYING }

private val SeaBrush = Brush.verticalGradient(listOf(SeaTop, SeaMid, SeaBottom))
private val PillShape = RoundedCornerShape(28.dp)
private val FrameShape = RoundedCornerShape(18.dp)
private val FrameInnerShape = RoundedCornerShape(12.dp)
private val FramePad = 6.dp
private val FrameGap = 10.dp

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by produceState<Result<Catalog>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching { PackRepository.loadCatalog(context) }
        }
    }

    Box(modifier.fillMaxSize().background(SeaBrush)) {
        WaveStrip(Modifier.align(Alignment.BottomCenter).fillMaxWidth())
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            when (val result = state) {
                null -> CenteredMessage("Cargando...")
                else -> result.fold(
                    onSuccess = { catalog ->
                        if (catalog.franchises.isEmpty()) {
                            CenteredMessage("No hay franquicias.")
                        } else {
                            Picker(catalog)
                        }
                    },
                    onFailure = { error ->
                        CenteredMessage(error.message ?: "No se pudo cargar el catálogo")
                    },
                )
            }
        }
    }
}

@Composable
private fun Picker(catalog: Catalog) {
    var step by rememberSaveable(stateSaver = StepSaver) {
        mutableStateOf(PickerStep.FRANCHISE)
    }
    var franchiseId by rememberSaveable { mutableStateOf("") }
    var modeId by rememberSaveable { mutableStateOf("") }
    var playId by rememberSaveable { mutableIntStateOf(0) }

    val franchise = catalog.franchises.find { it.id == franchiseId }
    val mode = franchise?.modes?.find { it.id == modeId }

    when {
        step == PickerStep.PLAYING && franchise != null && mode != null -> PackGame(
            franchise = franchise,
            mode = mode,
            playId = playId,
            onChange = { step = PickerStep.MODE },
        )
        step == PickerStep.MODE && franchise != null -> ChoiceScreen(
            title = franchise.title,
            choices = franchise.modes.map { item ->
                item.title to {
                    modeId = item.id
                    playId++
                    step = PickerStep.PLAYING
                }
            },
            onBack = { step = PickerStep.FRANCHISE },
        )
        else -> ChoiceScreen(
            title = "Elegí una franquicia",
            choices = catalog.franchises.map { item ->
                item.title to {
                    franchiseId = item.id
                    modeId = ""
                    step = PickerStep.MODE
                }
            },
        )
    }
}

@Composable
private fun ChoiceScreen(
    title: String,
    choices: List<Pair<String, () -> Unit>>,
    onBack: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            color = OnSea,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        choices.forEach { (label, onClick) ->
            GoldButton(symbol = "", label = label, onClick = onClick)
            Spacer(Modifier.height(12.dp))
        }
        if (onBack != null) {
            TextButton(onClick = onBack) {
                Text(
                    "Volver",
                    color = Gold,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun PackGame(
    franchise: Franchise,
    mode: Mode,
    playId: Int,
    onChange: () -> Unit,
) {
    val context = LocalContext.current
    val state by produceState<Result<Pack>?>(initialValue = null, franchise.id, mode.id) {
        value = withContext(Dispatchers.IO) {
            runCatching { PackRepository.loadPack(context, franchise, mode) }
        }
    }

    when (val result = state) {
        null -> Box(Modifier.fillMaxSize()) {
            ChangePackButton(onChange, Modifier.align(Alignment.TopStart))
            CenteredMessage("Cargando...")
        }
        else -> result.fold(
            onSuccess = { pack ->
                if (pack.cards.isEmpty()) {
                    Box(Modifier.fillMaxSize()) {
                        ChangePackButton(onChange, Modifier.align(Alignment.TopStart))
                        CenteredMessage("El pack no tiene cartas.")
                    }
                } else {
                    key(playId) {
                        Game(
                            pack = pack,
                            imageRoot = franchise.dir,
                            onChange = onChange,
                        )
                    }
                }
            },
            onFailure = { error ->
                Box(Modifier.fillMaxSize()) {
                    ChangePackButton(onChange, Modifier.align(Alignment.TopStart))
                    CenteredMessage(error.message ?: "No se pudo cargar el pack")
                }
            },
        )
    }
}

@Composable
private fun ChangePackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
    ) {
        Text("Cambiar", color = Gold, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Game(
    pack: Pack,
    imageRoot: String,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
    var fieldError by rememberSaveable { mutableStateOf(FieldError.NONE) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var misses by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var hints by rememberSaveable { mutableIntStateOf(InitialHints) }
    var zoomedPath by rememberSaveable { mutableStateOf<String?>(null) }
    var opened by rememberSaveable(stateSaver = OpenedSlotsSaver) { mutableStateOf(emptySet()) }

    val current = deck[index % deck.size]
    val pattern = remember(current.answer) { NamePattern.from(current.answer) }
    val focus = remember(current.id) { matcher.distinctiveWordIndexes(pattern.words) }

    fun resetRound() {
        guess = ""
        status = Status.PLAYING
        fieldError = FieldError.NONE
        zoomedPath = null
        opened = emptySet()
    }

    fun check() {
        if (status != Status.PLAYING) return
        if (guess.isBlank()) {
            fieldError = FieldError.EMPTY
            return
        }
        if (matcher.isCorrect(guess, current)) {
            status = Status.CORRECT
            score++
            streak++
            if (score % HitsPerHint == 0) hints++
            fieldError = FieldError.NONE
        } else {
            opened = pattern.reveal(guess, opened)
            fieldError = FieldError.WRONG
        }
    }

    fun useHint() {
        if (status != Status.PLAYING || hints <= 0) return
        val next = pattern.hint(opened, focus)
        if (next == opened) return
        opened = next
        hints--
    }

    fun giveUp() {
        status = Status.REVEALED
        misses++
        streak = 0
        fieldError = FieldError.NONE
    }

    fun next() {
        index = (index + 1) % deck.size
        resetRound()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ChangePackButton(onChange, Modifier.align(Alignment.Start))
        GameHeader(
            question = index + 1,
            total = deck.size,
            score = score,
            misses = misses,
            streak = streak,
        )

        CardImages(
            paths = current.images,
            imageRoot = imageRoot,
            onZoom = { zoomedPath = it },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
        )

        if (status == Status.PLAYING) {
            NameMask(pattern, opened)
            GuessField(
                value = guess,
                prompt = pack.prompt,
                error = fieldError,
                onValueChange = {
                    guess = it
                    fieldError = FieldError.NONE
                },
                onDone = { check() },
            )
            Spacer(Modifier.height(10.dp))
            GoldButton(symbol = "✓", label = "Comprobar", onClick = { check() })
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HintButton(
                    remaining = hints,
                    enabled = hints > 0 && pattern.closedCount(opened, focus) > 0,
                    onClick = { useHint() },
                    modifier = Modifier.weight(1f),
                )
                GiveUpButton(onClick = { giveUp() }, modifier = Modifier.weight(1f))
            }
        } else {
            Text(
                text = if (status == Status.CORRECT) "¡Correcto!" else "Era:",
                color = OnSea,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            val source = current.source
            Text(
                text = current.answer,
                style = MaterialTheme.typography.headlineSmall,
                color = Gold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                textDecoration = if (source != null) TextDecoration.Underline else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp)
                    .then(
                        if (source != null) {
                            Modifier.clickable { openSource(source) }
                        } else {
                            Modifier
                        },
                    ),
            )
            GoldButton(symbol = "→", label = "Siguiente", onClick = { next() })
        }
    }

    val zoomed = zoomedPath
    if (zoomed != null) {
        ZoomableImageDialog(path = zoomed, onDismiss = { zoomedPath = null })
    }
}

@Composable
private fun GameHeader(question: Int, total: Int, score: Int, misses: Int, streak: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        QuestionBadge(question, total)
        Column(horizontalAlignment = Alignment.End) {
            ScoreChip(score, misses)
            Text(
                text = "🔥  Racha: $streak",
                color = OnSea,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 6.dp, end = 4.dp),
            )
        }
    }
}

@Composable
private fun QuestionBadge(question: Int, total: Int) {
    Column(
        modifier = Modifier
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Parchment)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "$question/$total",
            color = ParchmentInk,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
        Text(
            text = "Pregunta",
            color = ParchmentInk,
            fontFamily = FontFamily.Serif,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun ScoreChip(score: Int, misses: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ScorePill)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("✓", color = HitGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.width(4.dp))
        Text("$score", color = OnSea, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("  |  ", color = OnSea.copy(alpha = 0.45f), fontSize = 16.sp)
        Text("✕", color = MissRed, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.width(4.dp))
        Text("$misses", color = OnSea, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun CardImages(
    paths: List<String>,
    imageRoot: String,
    onZoom: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val loaded = paths.map { path ->
        val assetPath = PackRepository.imageAssetPath(imageRoot, path)
        key(assetPath) { assetPath to rememberAssetBitmap(assetPath) }
    }
    val ready = loaded.mapNotNull { (assetPath, bitmap) ->
        bitmap?.let { assetPath to it }
    }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        if (ready.size != loaded.size || ready.isEmpty()) return@BoxWithConstraints
        val aspects = ready.map { (_, bitmap) ->
            bitmap.width.toFloat() / bitmap.height.toFloat()
        }
        val contentHeight = fittedContentHeight(maxWidth, maxHeight, aspects)
        if (contentHeight <= 0.dp) return@BoxWithConstraints
        Row(horizontalArrangement = Arrangement.spacedBy(FrameGap)) {
            ready.forEachIndexed { index, (assetPath, bitmap) ->
                FramedImage(
                    bitmap = bitmap,
                    onClick = { onZoom(assetPath) },
                    modifier = Modifier.size(
                        width = contentHeight * aspects[index] + FramePad * 2,
                        height = contentHeight + FramePad * 2,
                    ),
                )
            }
        }
    }
}

private fun fittedContentHeight(maxWidth: Dp, maxHeight: Dp, aspects: List<Float>): Dp {
    if (aspects.isEmpty() || aspects.any { !it.isFinite() || it <= 0f }) return 0.dp
    if (!maxWidth.value.isFinite() || !maxHeight.value.isFinite()) return 0.dp
    val count = aspects.size
    val fromHeight = maxHeight - FramePad * 2
    val chrome = FramePad * 2 * count + FrameGap * (count - 1)
    val fromWidth = (maxWidth - chrome) / aspects.sum()
    return minOf(fromHeight, fromWidth).coerceAtLeast(0.dp)
}

@Composable
private fun FramedImage(
    bitmap: ImageBitmap,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .shadow(6.dp, FrameShape)
            .clip(FrameShape)
            .background(Parchment)
            .clickable(onClick = onClick)
            .padding(FramePad),
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = "Imagen",
            modifier = Modifier
                .fillMaxSize()
                .clip(FrameInnerShape),
            contentScale = ContentScale.FillBounds,
        )
    }
}

@Composable
private fun NameMask(pattern: NamePattern, opened: Set<Pair<Int, Int>>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        pattern.words.forEachIndexed { wordIndex, word ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                word.forEachIndexed { letterIndex, letter ->
                    val shown = wordIndex to letterIndex in opened
                    Text(
                        text = if (shown) letter.uppercase() else "_",
                        color = if (shown) Gold else OnSea.copy(alpha = 0.45f),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun GuessField(
    value: String,
    prompt: String,
    error: FieldError,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(prompt) },
        leadingIcon = { Text("✏", fontSize = 18.sp) },
        singleLine = true,
        isError = error != FieldError.NONE,
        supportingText = {
            when (error) {
                FieldError.EMPTY -> Text("Escribí un nombre")
                FieldError.WRONG -> Text("Incorrecto, probá de nuevo")
                FieldError.NONE -> Unit
            }
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = PillShape,
        colors = guessFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun guessFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ParchmentInk,
    unfocusedTextColor = ParchmentInk,
    errorTextColor = ParchmentInk,
    cursorColor = GoldInk,
    errorCursorColor = MissRed,
    focusedContainerColor = Cream,
    unfocusedContainerColor = Cream,
    errorContainerColor = Cream,
    focusedBorderColor = Gold,
    unfocusedBorderColor = Color.Transparent,
    errorBorderColor = MissRed,
    focusedLeadingIconColor = CreamHint,
    unfocusedLeadingIconColor = CreamHint,
    errorLeadingIconColor = MissRed,
    focusedPlaceholderColor = CreamHint,
    unfocusedPlaceholderColor = CreamHint,
    errorPlaceholderColor = CreamHint,
    focusedSupportingTextColor = OnSea,
    unfocusedSupportingTextColor = OnSea,
    errorSupportingTextColor = Color(0xFFFFB4A8),
)

@Composable
private fun GoldButton(symbol: String, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = GoldInk,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
    ) {
        if (symbol.isNotEmpty()) {
            Text(symbol, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
private fun HintButton(
    remaining: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = PillShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Parchment,
            contentColor = ParchmentInk,
            disabledContainerColor = Parchment.copy(alpha = 0.35f),
            disabledContentColor = ParchmentInk.copy(alpha = 0.45f),
        ),
    ) {
        Text("💡", fontSize = 16.sp)
        Spacer(Modifier.width(6.dp))
        Text("Pista · $remaining", fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}

@Composable
private fun GiveUpButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = PillShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GiveUpBlue,
            contentColor = OnSea,
        ),
    ) {
        Text("⚑", fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text("Rendirme", fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}

@Composable
private fun WaveStrip(modifier: Modifier = Modifier) {
    Canvas(modifier.height(72.dp)) {
        val w = size.width
        val h = size.height
        fun wave(crest: Float, color: Color) {
            val path = Path().apply {
                moveTo(0f, h * crest)
                quadraticTo(w * 0.25f, h * (crest - 0.28f), w * 0.5f, h * crest)
                quadraticTo(w * 0.75f, h * (crest + 0.22f), w, h * (crest - 0.05f))
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path, color)
        }
        wave(0.55f, WaveDeep)
        wave(0.75f, WaveCrest.copy(alpha = 0.9f))
    }
}

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = OnSea, modifier = Modifier.padding(16.dp))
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
private fun AssetImage(path: String, modifier: Modifier = Modifier) {
    val bitmap = rememberAssetBitmap(path)
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = "Imagen",
            modifier = modifier,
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

private val StepSaver = Saver<PickerStep, String>(
    save = { it.name },
    restore = { PickerStep.valueOf(it) },
)

private val OpenedSlotsSaver = Saver<Set<Pair<Int, Int>>, String>(
    save = { opened -> opened.joinToString(",") { "${it.first}:${it.second}" } },
    restore = { raw ->
        if (raw.isEmpty()) {
            emptySet()
        } else {
            raw.split(',').map { slot ->
                val (word, letter) = slot.split(':')
                word.toInt() to letter.toInt()
            }.toSet()
        }
    },
)

private const val InitialHints = 3
private const val HitsPerHint = 3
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
