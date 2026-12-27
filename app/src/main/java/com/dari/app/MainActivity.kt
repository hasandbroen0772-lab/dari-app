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
            var loggedIn by remember { mutableStateOf(auth.currentUser != null) }
            var profileSaved by remember { mutableStateOf(false) }
            var loading by remember { mutableStateOf(auth.currentUser != null) }
            var status by remember { mutableStateOf("أدخل رقم هاتفك للتسجيل") }

            fun loadProfile() {
                val user = auth.currentUser
                if (user == null) {
                    loggedIn = false
                    loading = false
                    return
                }

                loading = true
                db.collection("users").document(user.uid).get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            fullName = document.getString("fullName") ?: ""
                            address = document.getString("address") ?: ""
                            profileSaved = fullName.isNotBlank() && address.isNotBlank()
                        }
                        loading = false
                    }
                    .addOnFailureListener {
                        status = "تعذر تحميل بياناتك: ${it.localizedMessage}"
                        loading = false
                    }
            }

            LaunchedEffect(Unit) {
                if (auth.currentUser != null) loadProfile()
            }

            MaterialTheme {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    when {
                        loading -> Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }

                        profileSaved -> PropertiesScreen()

                        !loggedIn -> Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("داري", style = MaterialTheme.typography.headlineLarge)
                            Text("عقارات النعمانية")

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
                                            phone.startsWith("0") -> "+964" + phone.drop(1)
                                            phone.startsWith("964") -> "+$phone"
                                            else -> "+964$phone"
                                        }

                                        status = "جارٍ إرسال الرمز..."

                                        val options = PhoneAuthOptions.newBuilder(auth)
                                            .setPhoneNumber(number)
                                            .setTimeout(60L, TimeUnit.SECONDS)
                                            .setActivity(this@MainActivity)
                                            .setCallbacks(object :
                                                PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                                                override fun onVerificationCompleted(
                                                    credential: PhoneAuthCredential
                                                ) {
                                                    auth.signInWithCredential(credential)
                                                        .addOnCompleteListener {
                                                            if (it.isSuccessful) {
                                                                loggedIn = true
                                                                loadProfile()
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
                                            }).build()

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
                                                        loadProfile()
                                                    } else {
                                                        status = "رمز التحقق غير صحيح"
                                                    }
                                                }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (codeSent) "تأكيد الرمز" else "إرسال رمز التحقق")
                            }

                            Text(status)
                        }

                        !profileSaved -> Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("أكمل معلومات حسابك")

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("الاسم الكامل") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("عنوان السكن") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val user = auth.currentUser

                                    if (user != null &&
                                        fullName.isNotBlank() &&
                                        address.isNotBlank()
                                    ) {
                                        status = "جارٍ الحفظ..."

                                        val data = hashMapOf(
                                            "fullName" to fullName.trim(),
                                            "address" to address.trim(),
                                            "phone" to (user.phoneNumber ?: ""),
                                            "createdAt" to
                                                com.google.firebase.firestore.FieldValue.serverTimestamp()
                                        )

                                        db.collection("users").document(user.uid)
                                            .set(data, SetOptions.merge())
                                            .addOnSuccessListener {
                                                profileSaved = true
                                                status = "تم حفظ معلوماتك"
                                            }
                                            .addOnFailureListener {
                                                status = "تعذر الحفظ: ${it.localizedMessage}"
                                            }
                                    } else {
                                        status = "يرجى ملء جميع الحقول"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("حفظ المعلومات")
                            }

                            Text(status)
                        }
                    }
                }
            }
        }
    }
}
