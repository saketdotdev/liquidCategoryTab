package com.shop.liquidcategorytab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shop.liquidcategorytab.ui.components.CategoryTabBar
import com.shop.liquidcategorytab.ui.components.sampleCategoryTabs
import kotlin.collections.get

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                GomiaMartApp()
            }
        }
    }
}

@Composable
fun GomiaMartApp() {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CategoryTabBar(
                tabs = sampleCategoryTabs,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            // Placeholder product grid/list below the tab bar — swap this
            // out for your actual HomeScreen content.
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sampleCategoryTabs[selectedTab].let { 8 }) { index ->
                    ProductPlaceholderCard(index = index)
                }
            }
        }
    }
}

@Composable
private fun ProductPlaceholderCard(index: Int) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF2F2F2)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(text = "Product #${index + 1}")
        }
    }
}