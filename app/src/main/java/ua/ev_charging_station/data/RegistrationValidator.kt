package ua.ev_charging_station.data

//логіка перевірки форми реєстрації.

class RegistrationValidator {

    // Імітація бази даних станції: email, які вже зареєстровані
    private val registeredEmails = mutableSetOf(
        "admin@evstation.ua",
        "operator@evstation.ua"
    )
    // Регулярний вираз для перевірки формату email (name@domain.ua)
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // ім'я не порожнє і не коротше 2 символів
    fun validateName(name: String): String? = when {
        name.isBlank() -> "Поле не може бути порожнім"
        name.trim().length < 2 -> "Ім'я має містити щонайменше 2 символи"
        else -> null
    }
    // емейл не порожній, правильний формат, ще не зареєстрований
    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Поле не може бути порожнім"
        !emailRegex.matches(email.trim()) -> "Некоректний формат email"
        isEmailTaken(email) -> "Цей email вже зареєстрований"
        else -> null
    }
    // пароль більше 8 символів, велика літера, цифра
    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Поле не може бути порожнім"
        password.length < 8 -> "Пароль має містити щонайменше 8 символів"
        !password.any { it.isUpperCase() } -> "Додайте хоча б одну велику літеру"
        !password.any { it.isDigit() } -> "Додайте хоча б одну цифру"
        else -> null
    }
    // повторний парольмає збігатися з паролем
    fun validateConfirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Поле не може бути порожнім"
        password != confirm -> "Паролі не співпадають"
        else -> null
    }
    // Оцінка надійності пароля для підказки під полем під час введення
    fun passwordStrength(password: String): String {
        var score = 0
        if (password.length >= 8) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when (score) {
            0, 1 -> "слабкий"
            2, 3 -> "середній"
            else -> "надійний"
        }
    }
    // перевірка унікальності
    fun isEmailTaken(email: String): Boolean =
        registeredEmails.contains(email.trim().lowercase())

    // Додавання нового email у "базу" після успішної реєстрації
    fun register(email: String) {
        registeredEmails.add(email.trim().lowercase())
    }
}
