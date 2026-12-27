package com.dari.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF10243A)
private val Gold = Color(0xFFD4AF37)
private val White = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DariApp()
        }
    }
}

@Composable
fun DariApp() {
    var selected by remember { mutableIntStateOf(0) }

    MaterialTheme {
        CompositionLocalProvider(
            LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
        ) {
            Scaffold(
                containerColor = Color(0xFFF5F5F5),
                bottomBar = {
                    NavigationBar(containerColor = Navy) {
                        listOf("الرئيسية", "البحث", "إضافة", "المفضلة", "حسابي")
                            .forEachIndexed { index, label ->
                                NavigationBarItem(
                                    selected = selected == index,
                                    onClick = { selected = index },
                                    icon = {},
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = Gold,
                                        unselectedTextColor = White,
                                        indicatorColor = Navy
                                    )
                                )
                            }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Navy)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "داري",
                            color = Gold,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        "عقارك بأمان مع داري",
                        modifier = Modifier.padding(20.dp),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        "عقارات النعمانية",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Gold,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        listOf(
                            "مرحباً بك في داري",
                            "البحث عن العقارات",
                            "إضافة عقار جديد",
                            "عقاراتك المفضلة",
                            "حساب المستخدم"
                        )[selected],
                        modifier = Modifier.padding(20.dp),
                        fontSize = 20.sp,
                        color = Navy
                    )
                }
            }
        }
    }
}
