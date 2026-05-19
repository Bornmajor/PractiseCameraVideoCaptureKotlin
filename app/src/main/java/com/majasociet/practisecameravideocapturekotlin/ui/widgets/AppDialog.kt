package com.majasociet.practisecameravideocapturekotlin.ui.widgets

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// Step 1: Generic dialog wrapper for title + message surfaces.
// Step 2: Callers can swap TODO buttons with concrete actions later.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDialog(
    title: String,
    description: String,
){
    AlertDialog(
        onDismissRequest = { /*TODO*/ },
        title = { Text(title) },
        text = { Text(description) },
        confirmButton = { /*TODO*/ },
        dismissButton = { /*TODO*/ }
    )

}