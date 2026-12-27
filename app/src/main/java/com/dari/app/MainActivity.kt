
package com.dari.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var phone by remember { mutableStateOf("") }
            var code by remember { mutableStateOf("") }
            var codeSent by remember { mutableStateOf(false) }
            var status by remember { mutableStateOf("أدخل رقم هاتفك للتسجيل") }

            MaterialTheme {
                CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides
                        androidx.compose.ui.unit.LayoutDirection.Rtl
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("داري", style = MaterialTheme.typography.headlineLarge)
                        Text("عقارات النعمانية")

                        Spacer(Modifier.height(24.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("رقم الهاتف") },
                            placeholder = { Text("07xxxxxxxxx") },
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

                        Spacer(Modifier.height(16.dp))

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

                                    status = "جارٍ إرسال رمز التحقق..."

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
                                                                status =
                                                                    if (it.isSuccessful)
                                                                        "تم تسجيل الدخول بنجاح"
                                                                    else
                                                                        "تعذر تسجيل الدخول"
                                                            }
                                                    }

                                                    override fun onVerificationFailed(
                                                        e: FirebaseException
                                                    ) {
                                                        status = "فشل إرسال الرمز: ${e.localizedMessage}"
                                                    }

                                                    override fun onCodeSent(
                                                        id: String,
                                                        token: PhoneAuthProvider.ForceResendingToken
                                                    ) {
                                                        verificationId = id
                                                        codeSent = true
                                                        status = "تم إرسال الرمز، أدخله هنا"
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
                                                status =
                                                    if (it.isSuccessful)
                                                        "تم تسجيل الدخول بنجاح"
                                                    else
                                                        "رمز التحقق غير صحيح"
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

                        Spacer(Modifier.height(16.dp))
                        Text(status)
                    }
                }
            }
        }
    }
}
