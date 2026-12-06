package ca.gbc.comp3074.group88.kitchensync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.navigation.AppNavigation
import ca.gbc.comp3074.group88.kitchensync.ui.theme.KitchenSyncTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // database will open on startup
        // the first time, it will add the seed data
        lifecycleScope.launch(Dispatchers.IO) {
            AppDatabase.getDatabase(applicationContext).openHelper.writableDatabase
        }

        enableEdgeToEdge()
        setContent {
            val settingsPrefs = remember {
                getSharedPreferences("kitchensync_settings", MODE_PRIVATE)
            }

            var darkMode by remember {
                mutableStateOf(
                    settingsPrefs.getBoolean("dark_mode", false)
                )
            }

            KitchenSyncTheme(darkTheme = darkMode) {
                AppNavigation(
                    modifier = Modifier.fillMaxSize(),
                    darkMode = darkMode,
                    onDarkModeChange = { enabled ->
                        darkMode = enabled

                        settingsPrefs.edit()
                            .putBoolean("dark_mode", enabled)
                            .apply()
                    }
                )
            }
        }
    }
}