package app.marlboroadvance.mpvex.ui.browser.dialogs

import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.AlertDialog
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import app.marlboroadvance.mpvex.shiroikuma.sk.m3.TextButton
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.utils.media.CopyPasteOps

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FileOperationProgressDialog(
  isOpen: Boolean,
  operationType: CopyPasteOps.OperationType,
  progress: CopyPasteOps.FileOperationProgress,
  onCancel: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!isOpen) return

  val operationName =
    when (operationType) {
      is CopyPasteOps.OperationType.Copy -> stringResource(R.string.fork_browser_copying_files)
      is CopyPasteOps.OperationType.Move -> stringResource(R.string.fork_browser_moving_files)
    }

  val isOperationComplete = progress.isComplete || progress.isCancelled || progress.error != null

  AlertDialog(
    onDismissRequest = {
      if (isOperationComplete) {
        onDismiss()
      }
    },
    title = {
      Text(
        text = operationName,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Status Messages
        when {
          progress.error != null -> {
            StatusCard(
              message = progress.error,
              containerColor = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
          progress.isComplete -> {
            StatusCard(
              message = stringResource(R.string.fork_browser_operation_completed),
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          progress.isCancelled -> {
            StatusCard(
              message = stringResource(R.string.fork_browser_operation_cancelled),
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }

        // Progress Section (only show during operation)
        if (!isOperationComplete) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Current File Info
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = stringResource(R.string.fork_browser_file_n_of_m, progress.currentFileIndex, progress.totalFiles),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = progress.currentFile,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            // Current File Progress
            ProgressSection(
              label = stringResource(R.string.fork_browser_current_file),
              progress = progress.currentFileProgress,
            )

            // Overall Progress
            ProgressSection(
              label = stringResource(R.string.fork_browser_overall_progress),
              progress = progress.overallProgress,
            )

            // Size Information
            Text(
              text = "${CopyPasteOps.formatBytes(
                progress.bytesProcessed,
              )} of ${CopyPasteOps.formatBytes(progress.totalBytes)}",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        // Summary (when complete)
        if (isOperationComplete) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryRow(
              label = stringResource(R.string.fork_browser_files_processed),
              value = "${progress.currentFileIndex} / ${progress.totalFiles}",
            )
            SummaryRow(
              label = stringResource(R.string.fork_browser_total_size),
              value = CopyPasteOps.formatBytes(progress.totalBytes),
            )
          }
        }
      }
    },
    confirmButton = {
      if (isOperationComplete) {
        Button(
          onClick = onDismiss,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
            ),
          shape = MaterialTheme.shapes.extraLarge,
        ) {
          Text(stringResource(R.string.done), fontWeight = FontWeight.Bold)
        }
      } else {
        TextButton(
          onClick = onCancel,
          shape = MaterialTheme.shapes.extraLarge,
        ) {
          Icon(
            imageVector = Icons.Default.Cancel,
            contentDescription = stringResource(R.string.generic_cancel),
            modifier = Modifier.padding(end = 4.dp),
          )
          Text(stringResource(R.string.generic_cancel), fontWeight = FontWeight.Medium)
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
    shape = MaterialTheme.shapes.extraLarge,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingDialog(
  isOpen: Boolean,
  message: String = stringResource(R.string.fork_browser_loading),
  onDismissRequest: () -> Unit = {},
) {
  if (!isOpen) return

  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = null,
    text = {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text = message,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
      }
    },
    confirmButton = {},
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
    shape = MaterialTheme.shapes.extraLarge,
  )
}

@Composable
private fun StatusCard(
  message: String,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
) {
  Card(
    colors =
      CardDefaults.cardColors(
        containerColor = containerColor,
      ),
    shape = MaterialTheme.shapes.extraLarge,
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyLarge,
      color = contentColor,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(20.dp),
    )
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProgressSection(
  label: String,
  progress: Float,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "${(progress * 100).toInt()}%",
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    LinearWavyProgressIndicator(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
      color = MaterialTheme.colorScheme.primary,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      stroke = WavyProgressIndicatorDefaults.linearIndicatorStroke,
      trackStroke = WavyProgressIndicatorDefaults.linearTrackStroke,
      gapSize = WavyProgressIndicatorDefaults.LinearIndicatorTrackGapSize,
      amplitude = { 0.5f },
      wavelength = WavyProgressIndicatorDefaults.LinearIndeterminateWavelength,
      waveSpeed = WavyProgressIndicatorDefaults.LinearIndeterminateWavelength,
      progress = {
        progress
      },
    )
  }
}

@Composable
private fun SummaryRow(
  label: String,
  value: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
