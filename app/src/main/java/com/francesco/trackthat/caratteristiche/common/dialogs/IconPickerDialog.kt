package com.francesco.trackthat.caratteristiche.common.dialogs

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R

val iconList = listOf(
    Icons.Default.ShoppingCart,
    Icons.Default.Fastfood,
    Icons.Default.Savings,
    Icons.Default.School,
    Icons.Default.Favorite,
    Icons.Default.Home,
    Icons.Default.CarRental,
    Icons.Default.Flight,
    Icons.Default.FitnessCenter,
    Icons.Default.LocalDrink
)

@Composable
fun IconPickerDialog(
    onPick: (ImageVector) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.choose_icon)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.height(200.dp)
            ) {
                items(iconList.size) { i ->
                    IconButton(
                        modifier = Modifier.height(56.dp),
                        onClick = { onPick(iconList[i]) }
                    ) {
                        Icon(iconList[i], contentDescription = null, modifier = Modifier.height(32.dp))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}
