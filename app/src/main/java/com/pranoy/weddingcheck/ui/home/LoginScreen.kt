package com.pranoy.weddingcheck.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pranoy.weddingcheck.data.AuthSession
import com.pranoy.weddingcheck.data.SupabaseConfig
import com.pranoy.weddingcheck.ui.theme.CardWhite
import com.pranoy.weddingcheck.ui.theme.Cream
import com.pranoy.weddingcheck.ui.theme.Ink
import com.pranoy.weddingcheck.ui.theme.InkSoft
import com.pranoy.weddingcheck.ui.theme.Red
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoginScreen(auth: AuthSession, onLoggedIn: () -> Unit) {
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .imePadding()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("본인 확인", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "${SupabaseConfig.ownerEmail}\n메일에 온 숫자 코드를 입력하세요.",
            color = InkSoft,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        if (sent) {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(8) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("인증 코드") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        Button(
            onClick = {
                if (busy) return@Button
                busy = true
                error = ""
                scope.launch {
                    val failure = withContext(Dispatchers.IO) {
                        if (sent) auth.verify(code) else auth.sendCode()
                    }
                    busy = false
                    if (failure == null) {
                        if (sent) onLoggedIn() else sent = true
                    } else {
                        error = failure
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = CardWhite),
        ) {
            if (busy) {
                CircularProgressIndicator(color = CardWhite, strokeWidth = 2.dp, modifier = Modifier.height(18.dp))
            } else {
                Text(if (sent) "확인" else "인증 메일 보내기", fontWeight = FontWeight.Bold)
            }
        }
        if (sent) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (busy) return@Button
                    busy = true
                    error = ""
                    scope.launch {
                        val failure = withContext(Dispatchers.IO) { auth.sendCode() }
                        busy = false
                        error = failure ?: "메일을 다시 보냈습니다. 그 메일의 숫자 코드를 입력하세요."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardWhite, contentColor = Ink),
            ) {
                Text("메일 다시 받기")
            }
        }
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = Red, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}
