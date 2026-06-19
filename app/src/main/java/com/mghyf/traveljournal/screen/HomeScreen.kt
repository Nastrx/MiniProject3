package com.mghyf.traveljournal.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mghyf.traveljournal.database.JournalEntity
import com.mghyf.traveljournal.viewmodel.TravelUiState

@Composable
fun HomeScreen(
    uiState: TravelUiState,
    onEdit: (JournalEntity) -> Unit,
    onDelete: (JournalEntity) -> Unit
) {
    var deleteTarget by remember { mutableStateOf<JournalEntity?>(null) }

    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            text = { Text("Hapus catatan \"${deleteTarget?.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget?.let(onDelete)
                    deleteTarget = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Batal") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "Catatan saya",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            if (uiState.journals.isEmpty()) {
                EmptyJournal()
            } else if (uiState.useGrid) {
                JournalGrid(uiState.journals, onEdit) { deleteTarget = it }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.journals.forEach { item ->
                        JournalCard(item, onEdit = { onEdit(item) }, onDelete = { deleteTarget = item })
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalGrid(
    journals: List<JournalEntity>,
    onEdit: (JournalEntity) -> Unit,
    onDelete: (JournalEntity) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(420.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(journals) { item ->
            JournalCard(item, compact = true, onEdit = { onEdit(item) }, onDelete = { onDelete(item) })
        }
    }
}

@Composable
private fun JournalCard(
    item: JournalEntity,
    compact: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(12.dp)) {
            item.localImageUri?.let {
                AsyncImage(
                    model = it,
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 88.dp else 140.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(item.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(item.destination, style = MaterialTheme.typography.labelMedium)
            if (!compact) {
                Text(item.note, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus")
                }
            }
            if (!item.isSynced) {
                AssistChip(onClick = {}, label = { Text("Tersimpan offline") })
            }
        }
    }
}

@Composable
private fun EmptyJournal() {
    OutlinedButton(
        onClick = {},
        enabled = false,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Belum ada catatan. Tekan tombol + untuk menambahkan.")
    }
}
