package com.example.mobileactionnotes

import android.os.Bundle
import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobileactionnotes.ui.theme.MobileActionNotesTheme
import androidx.core.content.edit


data class ActionCard(
    val id: Int,
    val title: String,
    val category: String,
    val priority: String,
    val steps: String
)

fun saveCards(context: Context, cards: List<ActionCard>) {
    val sharedPreferences = context.getSharedPreferences("mobile_action_notes", Context.MODE_PRIVATE)

    val savedText = cards.joinToString("|||CARD|||") { card ->
        listOf(
            card.id.toString(),
            card.title,
            card.category,
            card.priority,
            card.steps
        ).joinToString("|||FIELD|||")
    }

    sharedPreferences.edit {
        putString("cards", savedText)
    }
}

fun loadCards(context: Context): List<ActionCard> {
    val sharedPreferences = context.getSharedPreferences("mobile_action_notes", Context.MODE_PRIVATE)
    val savedText = sharedPreferences.getString("cards", "") ?: ""

    if (savedText.isBlank()) {
        return emptyList()
    }

    return savedText.split("|||CARD|||").mapNotNull { cardText ->
        val parts = cardText.split("|||FIELD|||")

        if (parts.size == 5) {
            ActionCard(
                id = parts[0].toIntOrNull() ?: 0,
                title = parts[1],
                category = parts[2],
                priority = parts[3],
                steps = parts[4]
            )
        } else {
            null
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileActionNotesTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MobileActionNotesApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MobileActionNotesApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var nextId by remember { mutableIntStateOf(1) }
    var selectedCardId by remember { mutableStateOf<Int?>(null) }

    val cards = remember { mutableStateListOf<ActionCard>() }

    LaunchedEffect(Unit) {
        val loadedCards = loadCards(context)
        cards.clear()
        cards.addAll(loadedCards)

        nextId = if (loadedCards.isEmpty()) {
            1
        } else {
            loadedCards.maxOf { it.id } + 1
        }
    }

    fun clearFields() {
        title = ""
        category = ""
        priority = ""
        steps = ""
        selectedCardId = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mobile Action Notes",
            style = MaterialTheme.typography.headlineMedium
        )



        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Create, save, edit, and delete reusable action note cards."
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (selectedCardId == null) {
                "Mode: New Card"
            } else {
                "Mode: Editing Selected Card"
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = priority,
            onValueChange = { priority = it },
            label = { Text("Priority") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = steps,
            onValueChange = { steps = it },
            label = { Text("Steps") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
            onClick = {
                if (title.isBlank()) {
                    message = "Title is required."
                } else if (steps.isBlank()) {
                    message = "Steps are required."
                } else if (
                    title.contains("|||") ||
                    category.contains("|||") ||
                    priority.contains("|||") ||
                    steps.contains("|||")
                ) {
                    message = "Do not use ||| in card text."
                } else {
                    val newCard = ActionCard(
                        id = nextId,
                        title = title.trim(),
                        category = category.ifBlank { "General" }.trim(),
                        priority = priority.ifBlank { "Normal" }.trim(),
                        steps = steps.trim()
                    )

                    cards.add(newCard)
                    nextId++

                    saveCards(context, cards)

                    clearFields()
                    message = "Card added."
                }
            }
        ) {
            Text("Add Card")
        }

            Button(
                onClick = {
                    val idToUpdate = selectedCardId

                    if (idToUpdate == null) {
                        message = "Select a card before updating."
                    } else if (title.isBlank()) {
                        message = "Title is required."
                    } else if (steps.isBlank()) {
                        message = "Steps are required."
                    } else if (
                        title.contains("|||") ||
                        category.contains("|||") ||
                        priority.contains("|||") ||
                        steps.contains("|||")
                    ) {
                        message = "Do not use ||| in card text."
                    } else {
                        val cardIndex = cards.indexOfFirst { it.id == idToUpdate }

                        if (cardIndex >= 0) {
                            cards[cardIndex] = ActionCard(
                                id = idToUpdate,
                                title = title.trim(),
                                category = category.ifBlank { "General" }.trim(),
                                priority = priority.ifBlank { "Normal" }.trim(),
                                steps = steps.trim()
                            )

                            saveCards(context, cards)

                            clearFields()
                            message = "Card updated."
                        } else {
                            message = "Selected card was not found."
                        }
                    }
                }
            ) {
                Text("Update")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val idToDelete = selectedCardId

                    if (idToDelete == null) {
                        message = "Select a card before deleting."
                    } else {
                        val removed = cards.removeIf { it.id == idToDelete }

                        if (removed) {
                            saveCards(context, cards)

                            clearFields()
                            message = "Card deleted."
                        } else {
                            message = "Selected card was not found."
                        }
                    }
                }
            ) {
                Text("Delete")
            }

            Button(
                onClick = {
                    clearFields()
                    message = "Fields cleared."
                }
            ) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = message)

        if (selectedCardId != null) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Selected card is loaded above for editing or deleting."
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Saved Cards",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (cards.isEmpty()) {
            Text("No cards saved yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cards) { card ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCardId = card.id
                                title = card.title
                                category = card.category
                                priority = card.priority
                                steps = card.steps
                                message = "Selected: ${card.title}"
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Category: ${card.category}")
                            Text("Priority: ${card.priority}")
                            Text("Steps: ${card.steps}")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MobileActionNotesPreview() {
    MobileActionNotesTheme {
        MobileActionNotesApp()
    }
}