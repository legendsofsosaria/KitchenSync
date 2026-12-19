package ca.gbc.comp3074.group88.kitchensync.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.group88.kitchensync.models.RecipeImportResult

@Composable
fun RecipeImportResultDialog(
    result: RecipeImportResult,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (result.failed > 0)
                    "Import Finished with Errors"
                else
                    "Import Complete"
            )
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Total recipes: ${result.total}",
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider()

                Text(
                    text = "Successfully imported: ${result.imported}"
                )

                Text(
                    text = "Duplicates skipped: ${result.skipped}"
                )

                Text(
                    text = "Failed: ${result.failed}",
                    color = if (result.failed > 0)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                if (result.errors.isNotEmpty()) {
                    HorizontalDivider()

                    Text(
                        text = "Import Errors",
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(result.errors) { error ->
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}