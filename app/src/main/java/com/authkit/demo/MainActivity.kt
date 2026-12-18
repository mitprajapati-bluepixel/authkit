package com.authkit.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.authkit.demo.navigation.DemoNavGraph
import com.authkit.demo.ui.theme.AuthKitDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AuthKitDemoTheme {
                DemoNavGraph()
            }
        }
    }
}
