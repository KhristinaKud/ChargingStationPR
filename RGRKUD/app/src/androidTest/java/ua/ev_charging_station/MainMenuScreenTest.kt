package ua.ev_charging_station

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import org.junit.Rule
import org.junit.Test
import ua.ev_charging_station.data.NetworkSummary
import ua.ev_charging_station.screens.MainMenuScreen

// UI-тест головного меню
class MainMenuScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun guestSeesLoginAndNoErrorLog() {
        composeTestRule.setContent {
            MainMenuScreen(rememberNavController(), userName = "", userEmail = "", isGuest = true, role = null)
        }
        composeTestRule.onNodeWithText("Ви увійшли як гість").assertIsDisplayed()
        composeTestRule.onNodeWithText("Увійти").assertExists()
        composeTestRule.onNodeWithText("Журнал помилок").assertDoesNotExist()
        composeTestRule.onNodeWithText("Обслуговування станції").assertDoesNotExist()
    }

    @Test
    fun adminSeesErrorLogAndNetworkStats() {
        composeTestRule.setContent {
            MainMenuScreen(
                rememberNavController(), "Христина", "k@ev.ua", isGuest = false, role = "ADMIN",
                summary = NetworkSummary(stationsCount = 5, freePorts = 7)
            )
        }
        composeTestRule.onNodeWithText("Вітаємо, Христина!").assertIsDisplayed()
        composeTestRule.onNodeWithText("7").assertIsDisplayed()
        composeTestRule.onNodeWithText("Обслуговування станції").assertExists()
        composeTestRule.onNodeWithText("Журнал помилок").assertExists()
        composeTestRule.onNodeWithText("Вийти").assertExists()
    }
}
