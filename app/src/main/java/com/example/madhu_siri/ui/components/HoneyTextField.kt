package com.example.madhu_siri.ui.components
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madhu_siri.ui.theme.DarkBrown
import com.example.madhu_siri.ui.theme.HoneyYellow
import com.example.madhu_siri.ui.theme.LeafGreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoneyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    placeholder: String? = null,
    leadingEmoji: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
) {
    val visualTransformation: VisualTransformation =
        if (isPassword) PasswordVisualTransformation() else VisualTransformation.None

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 13.sp) },
        placeholder = { placeholder?.let { Text(it, fontSize = 13.sp, color = Color(0xFF8A6D5A)) } },
        leadingIcon = if (leadingEmoji != null) {
            { Text(text = leadingEmoji, fontSize = 18.sp) }
        } else null,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LeafGreen.copy(alpha = 0.9f),
            unfocusedBorderColor = Color(0xFFCEBEA7),
            focusedLabelColor = LeafGreen.copy(alpha = 0.95f),
            unfocusedLabelColor = Color(0xFF7A5B49),
            cursorColor = LeafGreen,
        )
    )
}

