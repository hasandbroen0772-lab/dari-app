
package com.dari.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

data class DariUser(
    val id: String = "",
    val fullName: String = "",
    val phone: String = "",
    val address: String = ""
)

@Composable
fun AdminActivity() {
    var users by remember { mutableStateOf(emptyList<DariUser>()) }
    var status by remember { mutableStateOf("جاري تحميل الحسابات") }

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance()
            .collection("users")
            .get()
            .addOnSuccessListener { result ->
                users = result.documents.mapNotNull { doc ->
                    doc.toObject(DariUser::class.java)?.copy(id = doc.id)
                }
                status = "عدد الحسابات: ${users.size}"
            }
            .addOnFailureListener {
                status = "تعذر تحميل الحسابات"
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "إدارة داري",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(status)

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(users) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("الاسم: ${user.fullName}")
                        Text("الهاتف: ${user.phone}")
                        Text("العنوان: ${user.address}")
                    }
                }
            }
        }
    }
}
