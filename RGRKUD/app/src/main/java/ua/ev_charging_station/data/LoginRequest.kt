package ua.ev_charging_station.data

import com.google.gson.annotations.SerializedName

//тіло запиту на вхід
data class LoginRequest(
    @SerializedName("Username") val username: String,
    @SerializedName("Password") val password: String
)
