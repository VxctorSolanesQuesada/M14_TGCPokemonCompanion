package com.M14.tcg.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import com.M14.tcg.R
import com.M14.tcg.data.PokemonCard
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(userId: String, onNavigateBack: () -> Unit) {
    val paddingMedium = dimensionResource(id = R.dimen.padding_medium)
    val miUrlFirebase = "https://pokemontcg-ca4f6-default-rtdb.europe-west1.firebasedatabase.app/"

    var savedCards by remember { mutableStateOf<List<PokemonCard>>(emptyList()) }

    val totalCollectionValue = remember(savedCards) {
        savedCards.sumOf { it.marketPrice * it.quantity }
    }

    DisposableEffect(userId) {
        val database = FirebaseDatabase.getInstance(miUrlFirebase)
            .getReference("users").child(userId).child("collection")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<PokemonCard>()
                for (cardSnapshot in snapshot.children) {
                    val card = cardSnapshot.getValue(PokemonCard::class.java)
                    if (card != null) list.add(card)
                }
                savedCards = list
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        database.addValueEventListener(listener)
        onDispose { database.removeEventListener(listener) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.my_collection)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 16.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(paddingMedium)
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Valor de la Colección:", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = String.format("$%.2f", totalCollectionValue),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    ) { innerPadding ->
        if (savedCards.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(text = "Aún no tienes cartas en tu colección.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).padding(paddingMedium),
                verticalArrangement = Arrangement.spacedBy(paddingMedium)
            ) {
                items(savedCards, key = { it.id }) { card ->
                    CollectionCardComponent(
                        card = card,
                        onRemoveClick = { cantidadAQuitar ->
                            val cardRef = FirebaseDatabase.getInstance(miUrlFirebase)
                                .getReference("users").child(userId).child("collection").child(card.id)

                            val restantes = card.quantity - cantidadAQuitar
                            if (restantes <= 0) {
                                cardRef.removeValue()
                            } else {
                                cardRef.child("quantity").setValue(restantes)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CollectionCardComponent(card: PokemonCard, onRemoveClick: (Int) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var quantityToRemove by remember(card.id) { mutableStateOf(1) }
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

    if (quantityToRemove > card.quantity) {
        quantityToRemove = card.quantity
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
                        Text("🃏", style = MaterialTheme.typography.headlineSmall)
                    }
                }

                Spacer(modifier = Modifier.width(paddingMedium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = card.name, style = MaterialTheme.typography.titleMedium)

                    Text(
                        text = "En posesión: ${card.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = stringResource(id = R.string.market_price, card.marketPrice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            onClick = { if (quantityToRemove > 1) quantityToRemove-- },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(35.dp)
                        ) { Text("-") }

                        Text(
                            text = quantityToRemove.toString(),
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )

                        FilledTonalButton(
                            onClick = { if (quantityToRemove < card.quantity) quantityToRemove++ },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(35.dp)
                        ) { Text("+") }
                    }

                    Button(
                        onClick = { onRemoveClick(quantityToRemove) },
                        modifier = Modifier.weight(1f).padding(start = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Quitar ($quantityToRemove)")
                    }
                }
            }
        }
    }
}