package id.my.anomali99.tikrartime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import id.my.anomali99.tikrartime.data.repository.MemorizationRepository
import id.my.anomali99.tikrartime.ui.main.MainScreen
import id.my.anomali99.tikrartime.ui.main.MainViewModel
import id.my.anomali99.tikrartime.ui.main.ViewModelFactory
import id.my.anomali99.tikrartime.ui.theme.TikrarTimeTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = MemorizationRepository(applicationContext)
        val factory = ViewModelFactory(repository)

        setContent {
            viewModel = viewModel(factory = factory)

            val isLegendaryUnlocked by viewModel.isLegendaryUnlocked.collectAsState()
            val forceDefaultTheme by viewModel.forceDefaultTheme.collectAsState()

            val useLegendary = isLegendaryUnlocked && !forceDefaultTheme

            TikrarTimeTheme(useLegendaryTheme = useLegendary) {
                MainScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.refreshData()
        }
    }
}