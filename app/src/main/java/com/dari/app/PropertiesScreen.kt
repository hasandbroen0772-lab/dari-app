
package com.dari.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class DariProperty(
    val title: String,
    val category: String,
    val price: String,
    val location: String,
    val description: String
)

@Composable
fun PropertiesScreen() {
    val properties = listOf(
        DariProperty(
            "بيت للبيع",
            "بيوت",
            "حسب الاتفاق",
            "النعمانية",
            "تفاصيل العقار قريباً"
        ),
        DariProperty(
            "أرض للبيع",
            "أراضي",
            "حسب الاتفاق",
            "النعمانية",
            "تفاصيل العقار قريباً"
        ),
        DariProperty(
            "شقة للإيجار",
            "شقق",
            "حسب الاتفاق",
            "النعمانية",
            "تفاصيل العقار قريباً"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                "عقارات داري",
                style = MaterialTheme.typography.headlineMedium
            )
            Text("عقارات مدينة النعمانية")
            Spacer(Modifier.height(16.dp))
        }

        items(properties) { property ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        property.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text("النوع: ${property.category}")
                    Text("السعر: ${property.price}")
                    Text("الموقع: ${property.location}")
                    Text(property.description)

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val phone = "9647879995930"
                            val message = Uri.encode(
                                "السلام عليكم، أريد الاستفسار عن: ${property.title} - ${property.location}"
                            )
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/$phone?text=$message")
                            )
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching {
                                androidx.compose.ui.platform.LocalContext.current
                                    .startActivity(intent)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("طلب التواصل مع داري")
                    }
                }
            }
        }
    }
}
