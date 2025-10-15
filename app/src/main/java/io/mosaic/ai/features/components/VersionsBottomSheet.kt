package io.mosaic.ai.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.mosaic.ai.api.ProjectVersionResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionsBottomSheet(
    versions: List<ProjectVersionResponse>,
    currentVersionId: String,
    isRollbackLoading: Boolean = false,
    rollbackingVersionId: String? = null,
    onRollback: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Versions",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val sortedVersions =
                    versions.distinctBy { it.versionId }.sortedByDescending { it.createdAt }
                val currentVersion = sortedVersions.find { it.versionId == currentVersionId }
                val otherVersions = sortedVersions.filter { it.versionId != currentVersionId }

                // Current Version Section
                if (currentVersion != null) {
                    item {
                        Text(
                            text = "Current Version",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        VersionItem(
                            version = currentVersion,
                            isCurrentVersion = true,
                            isRollbackLoading = isRollbackLoading,
                            rollbackingVersionId = rollbackingVersionId,
                            onRollback = onRollback
                        )
                    }
                }

                // Previous Versions Section
                if (otherVersions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Previous Versions",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                        )
                    }
                    items(otherVersions) { version ->
                        VersionItem(
                            version = version,
                            isCurrentVersion = false,
                            isRollbackLoading = isRollbackLoading,
                            rollbackingVersionId = rollbackingVersionId,
                            onRollback = onRollback
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun VersionItem(
    version: ProjectVersionResponse,
    isCurrentVersion: Boolean,
    isRollbackLoading: Boolean,
    rollbackingVersionId: String?,
    onRollback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF2A2A2A),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = version.prompt,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Version ${version.versionId}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    if (isCurrentVersion) {
                        Surface(
                            color = Color(0xFFE4A276),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Current",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = Color.White
                            )
                        }
                    }
                }
            }
            
            if (!isCurrentVersion) {
                if (rollbackingVersionId == version.versionId && isRollbackLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFFE4A276),
                        strokeWidth = 2.dp
                    )
                } else {
                    TextButton(
                        onClick = { onRollback(version.versionId) },
                        enabled = !isRollbackLoading,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFFE4A276)
                        )
                    ) {
                        Text(
                            text = "Rollback",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}