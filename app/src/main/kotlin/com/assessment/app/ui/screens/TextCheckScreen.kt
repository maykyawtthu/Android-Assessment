package com.assessment.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Test tags
const val TAG_CONTENT_TEXT    = "content_text"
const val TAG_BTN_TEST_TEXT   = "btn_test_text"
const val TAG_BTN_NOT_TEST    = "btn_not_test_text"

// The display text — the instrumentation APK checks this value
const val CONTENT_TEXT = "test text 1"

@Composable
fun TextCheckScreen(
    onTestText: () -> Unit,
    onNotTestText: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = CONTENT_TEXT,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(bottom = 48.dp)
                .testTag(TAG_CONTENT_TEXT)
        )

        Button(
            onClick = onTestText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag(TAG_BTN_TEST_TEXT)
        ) {
            Text("Test text")
        }

        OutlinedButton(
            onClick = onNotTestText,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TAG_BTN_NOT_TEST)
        ) {
            Text("Not test text")
        }
    }
}
