package com.example.dogbreeds.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dogbreeds.ui.DogViewModel
import com.example.dogbreeds.ui.components.BreedImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedDetailScreen(
    breedId: Int,
    viewModel: DogViewModel,
    onBack: () -> Unit
) {
    val breed by viewModel.observeBreedDetails(breedId).collectAsStateWithLifecycle(initialValue = null)
    var galleryUrls by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(breed?.id) {
        breed?.let {
            galleryUrls = viewModel.loadGallery(it.id, it.imageUrl)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(breed?.name ?: "Детали породы") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        val currentBreed = breed
        if (currentBreed == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val images = galleryUrls.ifEmpty { listOf(currentBreed.imageUrl) }
        val pagerState = rememberPagerState(pageCount = { images.size })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(16.dp))
            ) { page ->
                BreedImage(
                    url = images[page],
                    contentDescription = currentBreed.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (images.size > 1) {
                Text(
                    text = "Фото ${pagerState.currentPage + 1} из ${images.size}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { viewModel.toggleFavorite(currentBreed) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (currentBreed.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (currentBreed.isFavorite) "Убрать из избранного" else "В избранное")
            }

            Spacer(Modifier.height(16.dp))
            DetailRow("Темперамент", currentBreed.temperament)
            DetailRow("Продолжительность жизни", currentBreed.lifeSpan)
            currentBreed.origin?.takeIf { it.isNotBlank() }?.let {
                DetailRow("Происхождение", it)
            }
            currentBreed.description?.takeIf { it.isNotBlank() }?.let {
                DetailRow("Описание", it)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
