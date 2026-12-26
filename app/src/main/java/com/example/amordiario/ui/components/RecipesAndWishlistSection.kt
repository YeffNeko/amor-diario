package com.example.amordiario.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun CoupleRecipesSection(
    recipes: List<CoupleRecipeDoc>,
    onAddRecipe: (title: String, ingredients: String, notes: String?, emoji: String) -> Unit,
    onToggleRecipeStatus: (recipeId: String, currentStatus: String) -> Unit,
    onDeleteRecipe: (recipeId: String) -> Unit
) {
    val playSound = rememberPlaySound()
    var statusFilter by remember { mutableStateOf("all") } // "all", "pending", "completed"
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(recipes, statusFilter) {
        when (statusFilter) {
            "pending" -> recipes.filter { it.status != "completed" }
            "completed" -> recipes.filter { it.status == "completed" }
            else -> recipes
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.recipes_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.recipes_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            showAddDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_recipe_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.recipes_new_btn),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == "all",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "all"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.recipes_filter_all_fmt, recipes.size),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = statusFilter == "pending",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "pending"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.recipes_filter_todo_fmt, recipes.count { it.status != "completed" }),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = statusFilter == "completed",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "completed"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.recipes_filter_done_fmt, recipes.count { it.status == "completed" }),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🍝", fontSize = 34.sp)
                    Text(stringResource(R.string.recipes_empty_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        text = stringResource(R.string.recipes_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            filtered.forEach { recipe ->
                val done = recipe.status == "completed"
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                playSound(AppSoundEffect.SUCCESS)
                                onToggleRecipeStatus(recipe.id, recipe.status)
                            },
                            modifier = Modifier.testTag("toggle_recipe_${recipe.id}")
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = stringResource(
                                    if (done) R.string.recipes_toggle_todo_desc else R.string.recipes_toggle_done_desc
                                ),
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${recipe.emoji ?: "🍝"} ${recipe.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = stringResource(R.string.recipes_ingredients_fmt, recipe.ingredients),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!recipe.notes.isNullOrBlank()) {
                                Text(
                                    text = recipe.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = AmorReadableBodyFont
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (done) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                }
                            ) {
                                Text(
                                    text = stringResource(
                                        if (done) R.string.recipes_status_done else R.string.recipes_status_todo
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        IconButton(onClick = {
                            playSound(AppSoundEffect.TAP)
                            onDeleteRecipe(recipe.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.recipes_delete_desc))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var ingredients by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🍝") }
        val emojis = listOf("🍝", "🌮", "🍕", "🍰", "🍣", "🥞", "🥗")

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showAddDialog = false
            },
            title = { Text(stringResource(R.string.recipes_dialog_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        emojis.forEach { e ->
                            FilterChip(
                                selected = emoji == e,
                                onClick = {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    emoji = e
                                },
                                label = { Text(e, maxLines = 1, softWrap = false) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.recipes_field_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ingredients,
                        onValueChange = { ingredients = it },
                        label = { Text(stringResource(R.string.recipes_field_ingredients)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(stringResource(R.string.recipes_field_notes)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            playSound(AppSoundEffect.SUCCESS)
                            onAddRecipe(title, ingredients, notes.ifBlank { null }, emoji)
                            showAddDialog = false
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.recipes_save_btn),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        showAddDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.common_cancel),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )
    }
}

@Composable
fun CoupleWishlistSection(
    items: List<CoupleWishlistItemDoc>,
    onAddItem: (title: String, details: String?, category: String, emoji: String) -> Unit,
    onToggleStatus: (itemId: String, currentStatus: String) -> Unit,
    onDeleteItem: (itemId: String) -> Unit
) {
    val playSound = rememberPlaySound()
    var statusFilter by remember { mutableStateOf("all") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(items, statusFilter) {
        when (statusFilter) {
            "pending" -> items.filter { it.status != "completed" }
            "completed" -> items.filter { it.status == "completed" }
            else -> items
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.wishlist_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.wishlist_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            showAddDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_wishlist_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.wishlist_add_btn),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == "all",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "all"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.recipes_filter_all_fmt, items.size),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = statusFilter == "pending",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "pending"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.recipes_filter_todo_fmt, items.count { it.status != "completed" }),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = statusFilter == "completed",
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            statusFilter = "completed"
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.wishlist_filter_done_fmt, items.count { it.status == "completed" }),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🌠", fontSize = 34.sp)
                    Text(stringResource(R.string.wishlist_empty_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        text = stringResource(R.string.wishlist_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            filtered.forEach { wish ->
                val done = wish.status == "completed"
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                playSound(AppSoundEffect.SUCCESS)
                                onToggleStatus(wish.id, wish.status)
                            },
                            modifier = Modifier.testTag("toggle_wish_${wish.id}")
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = stringResource(
                                    if (done) R.string.recipes_toggle_todo_desc else R.string.recipes_toggle_done_desc
                                ),
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${wish.emoji ?: "🌟"} ${wish.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (!wish.details.isNullOrBlank()) {
                                Text(
                                    text = wish.details,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = AmorReadableBodyFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!wish.category.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = wish.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = AmorMetaSnasmFont,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (done) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (done) R.string.wishlist_status_done else R.string.recipes_status_todo
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        IconButton(onClick = {
                            playSound(AppSoundEffect.TAP)
                            onDeleteItem(wish.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.wishlist_delete_desc))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Viajes") }
        var emoji by remember { mutableStateOf("✈️") }
        val categories = listOf(
            "Viajes" to stringResource(R.string.wishlist_cat_travel),
            "Citas" to stringResource(R.string.wishlist_cat_dates),
            "Hogar" to stringResource(R.string.wishlist_cat_home),
            "Regalos" to stringResource(R.string.wishlist_cat_gifts),
            "Sueños" to stringResource(R.string.wishlist_cat_dreams)
        )
        val emojis = listOf("✈️", "🌟", "🏡", "🎁", "🎢", "🏖️", "💍")

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showAddDialog = false
            },
            title = { Text(stringResource(R.string.wishlist_dialog_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        emojis.forEach { e ->
                            FilterChip(
                                selected = emoji == e,
                                onClick = {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    emoji = e
                                },
                                label = { Text(e, maxLines = 1, softWrap = false) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { (catKey, catLabel) ->
                            FilterChip(
                                selected = category == catKey,
                                onClick = {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    category = catKey
                                },
                                label = {
                                    Text(
                                        catLabel,
                                        fontFamily = AmorMetaSnasmFont,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.wishlist_field_title)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text(stringResource(R.string.wishlist_field_details)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            playSound(AppSoundEffect.SUCCESS)
                            onAddItem(title, details.ifBlank { null }, category, emoji)
                            showAddDialog = false
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.wishlist_save_btn),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        showAddDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.common_cancel),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )
    }
}
