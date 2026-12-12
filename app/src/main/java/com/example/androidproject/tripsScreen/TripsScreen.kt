package com.example.androidproject.tripsScreen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidproject.ui.theme.AndroidProjectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    viewModel: TripsViewModel,
    onSignOut: () -> Unit,
    onOpenChat: () -> Unit
) {
    val context = LocalContext.current
    val currentSelected = viewModel.selectedEntry

    // If an offer is tapped, show the Offer Details screen
    if (currentSelected != null) {
        BackHandler {
            viewModel.closeDetails()
        }
        OfferDetailsScreen(
            entry = currentSelected,
            isFavorite = viewModel.isFavorite(currentSelected),
            displayCount = viewModel.getDisplayCount(currentSelected),
            onBack = { viewModel.closeDetails() },
            onToggleFavorite = {
                val added = viewModel.toggleFavorite(currentSelected)
                val msg = if (added) "Added to favorites" else "Removed from favorites"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            },
            onOpenChat = onOpenChat
        )
        return
    }

    var topMenuExpanded by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(text = "Confirmation") },
            text = { Text(text = "Please confirm log out intention ?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFFEF7FF),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Offers list",
                        fontSize = 20.sp,
                        color = Color(0xFF1C1B1F)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF3EDF7)
                ),
                actions = {
                    TextButton(onClick = { showSignOutDialog = true }) {
                        Text(
                            text = "SIGN OUT",
                            color = Color(0xFF1C1B1F),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }

                    Box {
                        IconButton(onClick = { topMenuExpanded = true }) {
                            MoreVertIcon()
                        }
                        DropdownMenu(
                            expanded = topMenuExpanded,
                            onDismissRequest = { topMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Reset list") },
                                onClick = {
                                    viewModel.resetList()
                                    topMenuExpanded = false
                                    Toast.makeText(context, "List has been reset!", Toast.LENGTH_SHORT).show()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Clear favorites") },
                                onClick = {
                                    viewModel.clearFavorites()
                                    topMenuExpanded = false
                                    Toast.makeText(context, "Favorites cleared!", Toast.LENGTH_SHORT).show()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Chat with us!") },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenChat()
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            items(
                items = viewModel.trips,
                key = { it.instanceId }
            ) { entry ->
                TripCard(
                    trip = entry.trip,
                    onClick = { viewModel.openDetails(entry) },
                    onAdd = { viewModel.addTrip(entry) },
                    onRemove = { viewModel.removeTrip(entry) }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfferDetailsScreen(
    entry: TripListEntry,
    isFavorite: Boolean,
    displayCount: Int,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenChat: () -> Unit
) {
    Scaffold(
        containerColor = Color(0xFFFEF7FF),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "<  ",
                            fontSize = 20.sp,
                            color = Color(0xFF1C1B1F),
                            modifier = Modifier.clickable { onBack() }
                        )
                        Text(
                            text = "Offer details",
                            fontSize = 20.sp,
                            color = Color(0xFF1C1B1F)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF3EDF7)
                ),
                actions = {
                    TextButton(onClick = onToggleFavorite) {
                        Text(
                            text = if (isFavorite) "REMOVE FROM FAVORITES" else "ADD TO FAVORITES",
                            color = Color(0xFF1C1B1F),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = entry.trip.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2930)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                Image(
                    painter = painterResource(id = entry.trip.imageRes),
                    contentDescription = entry.trip.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                Text(
                    text = entry.trip.price,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = entry.trip.fullDescription,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = Color(0xFF2B2930)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Details page displayed: $displayCount times",
                fontSize = 15.sp,
                color = Color(0xFF2B2930)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TripCard(
    trip: TripItem,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    var showContextDialog by remember { mutableStateOf(false) }

    if (showContextDialog) {
        Dialog(onDismissRequest = { showContextDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                Text(
                    text = trip.title,
                    color = Color(0xFF33B5E5),
                    fontSize = 20.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                )

                HorizontalDivider(
                    thickness = 2.dp,
                    color = Color(0xFF33B5E5)
                )

                Text(
                    text = "Add offer",
                    fontSize = 16.sp,
                    color = Color(0xFF1C1B1F),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showContextDialog = false
                            onAdd()
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color(0xFFE0E0E0)
                )

                Text(
                    text = "Remove offer",
                    fontSize = 16.sp,
                    color = Color(0xFF1C1B1F),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showContextDialog = false
                            onRemove()
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showContextDialog = true }
            )
    ) {
        Text(
            text = trip.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2B2930)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            Image(
                painter = painterResource(id = trip.imageRes),
                contentDescription = trip.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )

            Text(
                text = trip.price,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = trip.description,
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic,
            lineHeight = 18.sp,
            color = Color(0xFF2B2930)
        )
    }
}

@Composable
fun MoreVertIcon(tint: Color = Color(0xFF2B2930)) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val radius = 2.dp.toPx()
        val centerX = size.width / 2f
        val spacing = 6.dp.toPx()
        val centerY = size.height / 2f

        drawCircle(color = tint, radius = radius, center = Offset(centerX, centerY - spacing))
        drawCircle(color = tint, radius = radius, center = Offset(centerX, centerY))
        drawCircle(color = tint, radius = radius, center = Offset(centerX, centerY + spacing))
    }
}

//@Preview(showBackground = true)
//@Composable
//fun TripsScreenPreview() {
//    val context = androidx.compose.ui.platform.LocalContext.current
//    AndroidProjectTheme {
//        TripsScreen(
//            viewModel = TripsViewModel(context.applicationContext as android.app.Application),
//            onSignOut = {},
//            onOpenChat = {}
//        )
//    }
//}