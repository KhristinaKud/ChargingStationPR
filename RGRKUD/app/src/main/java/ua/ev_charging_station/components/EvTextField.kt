package ua.ev_charging_station.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.MainBgColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.SubtleText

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
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        isError = isError,
        // Для пароля символи замінюються крапками
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = PurpleCard,
            unfocusedBorderColor = MainBgColor,
            errorBorderColor = ErrorColor,
            focusedLabelColor = PurpleCard,
            unfocusedLabelColor = SubtleText,
            errorLabelColor = ErrorColor,
            focusedTextColor = InputBgColor,
            unfocusedTextColor = InputBgColor,
            errorTextColor = InputBgColor,
            cursorColor = PurpleCard,
            errorCursorColor = ErrorColor
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
