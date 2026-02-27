package com.itew4.productlistapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.itew4.productlistapplication.ui.productlist.ProductListScreen
import com.itew4.productlistapplication.ui.theme.ProductListAppTheme
import com.itew4.productlistapplication.ui.theme.ProductListApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Serves as the main entry point for the application, hosting the ProductListScreen
 * and applying the ProductListApplicationTheme.
 *
 * The ProductListApplicationTheme is defined in the ui.theme package and provides a consistent
 * look and feel across the app.
 * It defines color schemes, typography, and shapes that are used throughout the app's
 * UI components
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductListApplicationTheme {
                ProductListScreen()
            }
        }
    }
}