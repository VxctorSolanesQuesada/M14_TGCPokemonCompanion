package com.M14.tcg.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.M14.tcg.R
import com.M14.tcg.data.PokemonCard
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    userId: String,
    onNavigateToCollection: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }
    val miUrlFirebase = "https://pokemontcg-ca4f6-default-rtdb.europe-west1.firebasedatabase.app/"

    var profileImageUrl by remember { mutableStateOf("") }
    var profileBitmap by remember(profileImageUrl) { mutableStateOf<ImageBitmap?>(null) }

    val newsPagerState = rememberPagerState(pageCount = { 2 })

    LaunchedEffect(userId) {
        FirebaseDatabase.getInstance(miUrlFirebase)
            .getReference("users")
            .child(userId)
            .child("profile")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    profileImageUrl = snapshot.child("profileImageUrl").getValue(String::class.java) ?: ""
                }
            }
    }

    LaunchedEffect(profileImageUrl) {
        if (profileImageUrl.isNotEmpty() && profileImageUrl.startsWith("http")) {
            withContext(Dispatchers.IO) {
                try {
                    val url = URL(profileImageUrl)
                    val connection = url.openConnection() as java.net.HttpURLConnection
                    connection.doInput = true
                    connection.connect()
                    val bitmap = BitmapFactory.decodeStream(connection.inputStream)
                    profileBitmap = bitmap?.asImageBitmap()
                } catch (e: Exception) {
                    profileBitmap = null
                }
            }
        }
    }

    val mockCards = remember {
        listOf(
            PokemonCard("1", "Alakazam", "https://images.pokemontcg.io/base1/1.png", 80.64, "Rare Holo"),
            PokemonCard("2", "Blastoise", "https://images.pokemontcg.io/base1/2.png", 229.00, "Rare Holo"),
            PokemonCard("3", "Chansey", "https://images.pokemontcg.io/base1/3.png", 56.60, "Rare Holo"),
            PokemonCard("4", "Charizard", "https://images.pokemontcg.io/base1/4.png", 572.00, "Rare Holo"),
            PokemonCard("5", "Clefairy", "https://images.pokemontcg.io/base1/5.png", 36.05, "Rare Holo"),
            PokemonCard("6", "Gyarados", "https://images.pokemontcg.io/base1/6.png", 51.02, "Rare Holo"),
            PokemonCard("7", "Hitmonchan", "https://images.pokemontcg.io/base1/7.png", 25.84, "Rare Holo"),
            PokemonCard("8", "Machamp", "https://images.pokemontcg.io/base1/8.png", 34.66, "Rare Holo"),
            PokemonCard("9", "Magneton", "https://images.pokemontcg.io/base1/9.png", 36.98, "Rare Holo"),
            PokemonCard("10", "Mewtwo", "https://images.pokemontcg.io/base1/10.png", 78.14, "Rare Holo"),
            PokemonCard("11", "Nidoking", "https://images.pokemontcg.io/base1/11.png", 38.01, "Rare Holo"),
            PokemonCard("12", "Ninetales", "https://images.pokemontcg.io/base1/12.png", 38.98, "Rare Holo"),
            PokemonCard("13", "Poliwrath", "https://images.pokemontcg.io/base1/13.png", 36.10, "Rare Holo"),
            PokemonCard("14", "Raichu", "https://images.pokemontcg.io/base1/14.png", 71.09, "Rare Holo"),
            PokemonCard("15", "Venusaur", "https://images.pokemontcg.io/base1/15.png", 150.00, "Rare Holo"),
            PokemonCard("16", "Zapdos", "https://images.pokemontcg.io/base1/16.png", 55.87, "Rare Holo"),
            PokemonCard("17", "Beedrill", "https://images.pokemontcg.io/base1/17.png", 5.46, "Rare"),
            PokemonCard("18", "Dragonair", "https://images.pokemontcg.io/base1/18.png", 16.19, "Rare"),
            PokemonCard("19", "Dugtrio", "https://images.pokemontcg.io/base1/19.png", 10.96, "Rare"),
            PokemonCard("20", "Electabuzz", "https://images.pokemontcg.io/base1/20.png", 15.96, "Rare"),
            PokemonCard("21", "Electrode", "https://images.pokemontcg.io/base1/21.png", 7.52, "Rare"),
            PokemonCard("22", "Pidgeotto", "https://images.pokemontcg.io/base1/22.png", 11.10, "Rare"),
            PokemonCard("23", "Arcanine", "https://images.pokemontcg.io/base1/23.png", 4.38, "Uncommon"),
            PokemonCard("24", "Charmeleon", "https://images.pokemontcg.io/base1/24.png", 2.57, "Uncommon"),
            PokemonCard("25", "Dewgong", "https://images.pokemontcg.io/base1/25.png", 3.31, "Uncommon"),
            PokemonCard("26", "Dratini", "https://images.pokemontcg.io/base1/26.png", 2.36, "Uncommon"),
            PokemonCard("27", "Farfetch'd", "https://images.pokemontcg.io/base1/27.png", 2.00, "Uncommon"),
            PokemonCard("28", "Growlithe", "https://images.pokemontcg.io/base1/28.png", 2.00, "Uncommon"),
            PokemonCard("29", "Haunter", "https://images.pokemontcg.io/base1/29.png", 2.00, "Uncommon"),
            PokemonCard("30", "Ivysaur", "https://images.pokemontcg.io/base1/30.png", 4.00, "Uncommon"),
            PokemonCard("31", "Jynx", "https://images.pokemontcg.io/base1/31.png", 2.00, "Uncommon"),
            PokemonCard("32", "Kadabra", "https://images.pokemontcg.io/base1/32.png", 3.00, "Uncommon"),
            PokemonCard("33", "Kakuna", "https://images.pokemontcg.io/base1/33.png", 2.00, "Uncommon"),
            PokemonCard("34", "Machoke", "https://images.pokemontcg.io/base1/34.png", 2.00, "Uncommon"),
            PokemonCard("35", "Magikarp", "https://images.pokemontcg.io/base1/35.png", 3.00, "Uncommon"),
            PokemonCard("36", "Magmar", "https://images.pokemontcg.io/base1/36.png", 3.00, "Uncommon"),
            PokemonCard("37", "Nidorino", "https://images.pokemontcg.io/base1/37.png", 2.00, "Uncommon"),
            PokemonCard("38", "Poliwhirl", "https://images.pokemontcg.io/base1/38.png", 2.00, "Uncommon"),
            PokemonCard("39", "Porygon", "https://images.pokemontcg.io/base1/39.png", 2.84, "Uncommon"),
            PokemonCard("40", "Raticate", "https://images.pokemontcg.io/base1/40.png", 2.93, "Uncommon"),
            PokemonCard("41", "Seel", "https://images.pokemontcg.io/base1/41.png", 1.44, "Uncommon"),
            PokemonCard("42", "Wartortle", "https://images.pokemontcg.io/base1/42.png", 5.20, "Uncommon"),
            PokemonCard("43", "Abra", "https://images.pokemontcg.io/base1/43.png", 1.27, "Common"),
            PokemonCard("44", "Bulbasaur", "https://images.pokemontcg.io/base1/44.png", 4.21, "Common"),
            PokemonCard("45", "Caterpie", "https://images.pokemontcg.io/base1/45.png", 1.16, "Common"),
            PokemonCard("46", "Charmander", "https://images.pokemontcg.io/base1/46.png", 2.47, "Common"),
            PokemonCard("47", "Diglett", "https://images.pokemontcg.io/base1/47.png", 0.89, "Common"),
            PokemonCard("48", "Doduo", "https://images.pokemontcg.io/base1/48.png", 1.21, "Common"),
            PokemonCard("49", "Drowzee", "https://images.pokemontcg.io/base1/49.png", 0.82, "Common"),
            PokemonCard("50", "Gastly", "https://images.pokemontcg.io/base1/50.png", 0.90, "Common")
        )
    }

    val filteredCards = mockCards.filter { it.name.contains(searchQuery, ignoreCase = true) }
    val paddingMedium = dimensionResource(id = R.dimen.padding_medium)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { isSearchVisible = !isSearchVisible }) {
                Icon(Icons.Default.Search, contentDescription = "Buscar")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(paddingMedium)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(id = R.string.home_title), style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onNavigateToCollection) {
                        Text(stringResource(id = R.string.my_collection))
                    }
                    Spacer(modifier = Modifier.width(paddingMedium))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!,
                                contentDescription = "Perfil",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("P", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isSearchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(stringResource(id = R.string.search_hint)) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = paddingMedium)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalPager(
                state = newsPagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) { page ->
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (page == 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (page == 0) {
                            Text(
                                text = " ¡HUELGA GENERAL POKÉMON!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Todos los Pokémon están en huelga hasta que se apruebe esto.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "    ÚLTIMA HORA",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pikachu encontrado muerto fuera de ENTI",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Text(
                text = "• ".repeat(2).trimEnd().replaceRange(newsPagerState.currentPage * 2, newsPagerState.currentPage * 2 + 1, "      "),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Desliza la tarjeta de noticias para leer más",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(paddingMedium)
            ) {
                items(filteredCards) { card ->
                    CardComponent(card = card, onAddClick = { cantidadElegida ->
                        val cardRef = FirebaseDatabase.getInstance(miUrlFirebase)
                            .getReference("users").child(userId).child("collection").child(card.id)

                        cardRef.get().addOnSuccessListener { snapshot ->
                            val cantidadActual = snapshot.child("quantity").getValue(Int::class.java) ?: 0
                            val nuevaCantidad = cantidadActual + cantidadElegida

                            cardRef.setValue(card.copy(quantity = nuevaCantidad))
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun CardComponent(card: PokemonCard, onAddClick: (Int) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var quantityToAdd by remember { mutableStateOf(1) }
    val paddingMedium = dimensionResource(id = R.dimen.padding_medium)
    var imageBitmap by remember(card.imageUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(card.imageUrl) {
        if (card.imageUrl.isNotEmpty() && card.imageUrl.startsWith("http")) {
            withContext(Dispatchers.IO) {
                try {
                    val url = URL(card.imageUrl)
                    val connection = url.openConnection() as java.net.HttpURLConnection
                    connection.doInput = true
                    connection.connect()
                    val bitmap = BitmapFactory.decodeStream(connection.inputStream)
                    imageBitmap = bitmap?.asImageBitmap()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(paddingMedium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap!!,
                        contentDescription = "Imagen de ${card.name}",
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("", style = MaterialTheme.typography.headlineSmall)
                    }
                }

                Spacer(modifier = Modifier.width(paddingMedium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = card.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = card.rarity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = stringResource(id = R.string.market_price, card.marketPrice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(paddingMedium))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(
                            onClick = { if (quantityToAdd > 1) quantityToAdd-- },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(35.dp)
                        ) { Text("-") }

                        Text(
                            text = quantityToAdd.toString(),
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )

                        FilledTonalButton(
                            onClick = { quantityToAdd++ },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(35.dp)
                        ) { Text("+") }
                    }

                    Button(
                        onClick = {
                            onAddClick(quantityToAdd)
                            isExpanded = false
                        },
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    ) {
                        Text("Añadir ($quantityToAdd)")
                    }
                }
            }
        }
    }
}