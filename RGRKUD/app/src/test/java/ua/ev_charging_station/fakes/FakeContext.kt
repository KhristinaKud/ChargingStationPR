package ua.ev_charging_station.fakes

import android.content.ContextWrapper
import java.io.File

// Context для тестів: журнал помилок пишеться в тимчасову папку
class FakeContext(private val folder: File) : ContextWrapper(null) {
    override fun getFilesDir(): File = folder
}
