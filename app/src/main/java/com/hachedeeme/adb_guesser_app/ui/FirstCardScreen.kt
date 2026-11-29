package com.hachedeeme.adb_guesser_app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hachedeeme.adb_guesser_app.data.PackRepository
import com.hachedeeme.adb_guesser_app.domain.Pack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FirstCardScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by produceState<Result<Pack>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            runCatching { PackRepository.load(context) }
        }
    }

    when (val result = state) {
        null -> CenteredMessage("Cargando...", modifier)
        else -> result.fold(
            onSuccess = { pack -> FirstCard(pack, modifier) },
            onFailure = { error ->
                CenteredMessage(error.message ?: "No se pudo cargar el pack", modifier)
            },
        )
    }
}

@Composable
private fun FirstCard(pack: Pack, modifier: Modifier = Modifier) {
    val card = pack.cards.firstOrNull()
    if (card == null) {
        CenteredMessage("El pack no tiene cartas.", modifier)
        return
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(pack.title, style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            card.images.forEach { path ->
                AssetImage(
                    PackRepository.imageAssetPath(path),
                    Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
        Text(card.answer, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun AssetImage(path: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            context.assets.open(path).use {
                BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        }
    }

    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    }
}
