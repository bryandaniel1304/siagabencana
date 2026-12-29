package app.siagabencana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.siagabencana.ui.navigation.SiagaApp
import app.siagabencana.ui.theme.SiagaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SiagaTheme {
                SiagaApp()
            }
        }
    }
}
