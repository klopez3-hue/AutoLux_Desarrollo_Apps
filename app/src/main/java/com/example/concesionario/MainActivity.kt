package com.example.concesionario
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.concesionario.data.local.AppDatabase
import com.example.concesionario.ui.AutoLuxApp
import com.example.concesionario.ui.theme.ConcesionarioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(applicationContext)
        setContent {
            ConcesionarioTheme {
                AutoLuxApp(database = database)
            }
        }
    }
}
