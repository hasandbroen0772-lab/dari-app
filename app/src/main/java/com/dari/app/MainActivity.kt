
package com.dari.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var phone by remember { mutableStateOf("") }
            var code by remember { mutableStateOf("") }
            var fullName by remember { mutableStateOf("") }
            var address by remember { mutableStateOf("") }
            var codeSent by remember { mutableStateOf(false) }
            var loggedIn by remember {
                mutableStateOf(auth.currentUser != null)
            }
            var status by remember {
                mutableStateOf("أدخل رقم هاتفك للتسجيل")
            }

            MaterialTheme {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "داري",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text("عقارات النعمانية")

                        Spacer(Modifier.height(20.dp))

                        if (!loggedIn) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("رقم الهاتف") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (codeSent) {
                                OutlinedTextField(
                                    value = code,
                                    onValueChange = { code = it },
                                    label = { Text("رمز التحقق") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Button(
                                onClick = {
                                    if (!codeSent) {
                                        val number = when {
                                            phone.startsWith("+") -> phone
                                            phone.startsWith("0") ->
                                                "+964" + phone.drop(1)
                                            phone.startsWith("964") ->
                                                "+$phone"
                                            else -> "+964$phone"
                                        }

                                        status = "جارٍ إرسال الرمز..."

                                        val options =
                                            PhoneAuthOptions.newBuilder(auth)
                                                .setPhoneNumber(number)
                                                .setTimeout(60L, TimeUnit.SECONDS)
                                                .setActivity(this@MainActivity)
                                                .setCallbacks(
                                                    object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                                                        override fun onVerificationCompleted(
                                                            credential: PhoneAuthCredential
                                                        ) {
                                                            auth.signInWithCredential(credential)
                                                                .addOnCompleteListener {
                                                                    if (it.isSuccessful) {
                                                                        loggedIn = true
                                                                        status = "أكمل معلومات حسابك"
                                                                    } else {
                                                                        status = "تعذر تسجيل الدخول"
                                                                    }
                                                                }
                                                        }

                                                        override fun onVerificationFailed(
                                                            e: FirebaseException
                                                        ) {
                                                            status = "فشل الإرسال: ${e.localizedMessage}"
                                                        }

                                                        override fun onCodeSent(
                                                            id: String,
                                                            token: PhoneAuthProvider.ForceResendingToken
                                                        ) {
                                                            verificationId = id
                                                            codeSent = true
                                                            status = "أدخل رمز التحقق"
                                                        }
                                                    }
                                                )
                                                .build()

                                        PhoneAuthProvider.verifyPhoneNumber(options)
                                    } else {
                                        val id = verificationId
                                        if (id != null && code.isNotBlank()) {
                                            val credential =
                                                PhoneAuthProvider.getCredential(id, code)

                                            auth.signInWithCredential(credential)
                                                .addOnCompleteListener {
                                                    if (it.isSuccessful) {
                                                        loggedIn = true
                                                        status = "أكمل معلومات حسابك"
                                                    } else {
                                                        status = "رمز التحقق غير صحيح"
                                                    }
                                                }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (codeSent) "تأكيد الرمز"
                                    else "إرسال رمز التحقق"
                                )
                            }
                        } else {
                            Text("أكمل معلومات حسابك")

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("الاسم الكامل") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("عنوان السكن") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val user = auth.currentUser

                                    if (user != null &&
                                        fullName.isNotBlank() &&
                                        address.isNotBlank()
                                    ) {
                                        status = "جارٍ حفظ البيانات..."

                                        val data = hashMapOf(
                                            "fullName" to fullName.trim(),
                                            "address" to address.trim(),
                                            "phone" to (user.phoneNumber ?: ""),
                                            "createdAt" to
                                                com.google.firebase.firestore.FieldValue.serverTimestamp()
                                        )

                                        db.collection("users")
                                            .document(user.uid)
                                            .set(data, SetOptions.merge())
                                            .addOnSuccessListener {
                                                status = "تم حفظ معلومات حسابك"
                                            }
                                            .addOnFailureListener { e ->
                                                status = "تعذر الحفظ: ${e.localizedMessage}"
                                            }
                                    } else {
                                        status = "يرجى ملء جميع الحقول"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("حفظ المعلومات")
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(status)
                    }
                }
            }
        }
    }
}
