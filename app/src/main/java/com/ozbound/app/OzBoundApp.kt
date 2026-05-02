package com.ozbound.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ozbound.app.navigation.OzBoundNavGraph
import com.ozbound.app.ui.theme.OzBoundTheme

@Composable
fun OzBoundApp(sharedUrl: String?) {
    OzBoundTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            OzBoundNavGraph(sharedUrl = sharedUrl)
        }
    }
}
