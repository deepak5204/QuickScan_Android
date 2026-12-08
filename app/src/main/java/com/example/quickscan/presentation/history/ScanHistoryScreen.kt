package com.example.quickscan.presentation.history



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quickscan.domain.model.ScanHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScanHistoryScreen(
    scanHistory: List<ScanHistory>,
    onDeleteScan: (Long) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Scan History",
                    style = MaterialTheme.typography.titleLarge
                )

                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }
        }
    ) { paddingValues ->

        if (scanHistory.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No scan history yet")
                Text("Your scanned QR codes and barcodes will appear here.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = scanHistory,
                    key = { it.id }
                ) { scan ->

                    ScanHistoryItem(
                        scan = scan,
                        onDelete = {
                            onDeleteScan(scan.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanHistoryItem(
    scan: ScanHistory,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = scan.rawValue,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = scan.format,
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a",
                    Locale.getDefault()
                ).format(Date(scan.scannedAt)),
                style = MaterialTheme.typography.bodySmall
            )

            TextButton(
                onClick = onDelete
            ) {
                Text("Delete")
            }
        }
    }
}
