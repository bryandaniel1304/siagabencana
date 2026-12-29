package app.siagabencana

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class SiagaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // osmdroid needs a valid User-Agent (OSM tile policy) and an app-private
        // cache directory so it never asks for external-storage permissions.
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "SiagaBencana/$packageName"
        val base = File(filesDir, "osmdroid")
        config.osmdroidBasePath = base
        config.osmdroidTileCache = File(base, "tiles")
    }
}
