package ua.ev_charging_station.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ua.ev_charging_station.ui.theme.ErrorLight
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.MainBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.TextLight

// Поле вводу в стилі застосунку
@Composable
fun EvTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    isPassword: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        shape = RoundedCornerShape(10.dp),
        singleLine = true,
        isError = isError,
        // Для пароля символи замінюються крапками
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = InputBgColor,
            unfocusedContainerColor = InputBgColor,
            errorContainerColor = InputBgColor,
            focusedIndicatorColor = PurpleAccent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = ErrorLight,
            focusedLabelColor = PurpleAccent,
            unfocusedLabelColor = MainBgColor,
            errorLabelColor = ErrorLight,
            focusedTextColor = TextLight,
            unfocusedTextColor = TextLight,
            errorTextColor = TextLight,
            errorCursorColor = ErrorLight
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
