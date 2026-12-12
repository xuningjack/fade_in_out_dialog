package com.example.android_dialog.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_dialog.R
import com.example.android_dialog.ui.dialog.FadeAnimDialog
import com.example.android_dialog.ui.dialog.FadeDialogEvent

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    FadeAnimDialog(
        visible = viewModel.dialogRequested,
        onDismissed = viewModel::onDialogHidden,
        onEvent = viewModel::onFadeEvent,
    )

    Scaffold { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.home_body),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                StatusChip(event = viewModel.latestEvent)
                Spacer(Modifier.height(36.dp))
                Button(
                    onClick = viewModel::openDialog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = stringResource(R.string.show_dialog))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(event: FadeDialogEvent?) {
    val label = when (event) {
        null -> stringResource(R.string.status_idle)
        FadeDialogEvent.EnterStart -> stringResource(R.string.status_enter_start)
        FadeDialogEvent.EnterEnd -> stringResource(R.string.status_enter_end)
        FadeDialogEvent.ExitStart -> stringResource(R.string.status_exit_start)
        FadeDialogEvent.ExitEnd -> stringResource(R.string.status_exit_end)
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = stringResource(R.string.status_prefix, label),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}
