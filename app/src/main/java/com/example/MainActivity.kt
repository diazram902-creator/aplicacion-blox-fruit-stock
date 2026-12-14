package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.Coil
import coil.ImageLoader
import com.example.alerts.StockAlertManager
import com.example.data.BloxStockRepository
import com.example.data.firebase.CommunityTradeRepository
import com.example.data.firebase.UserPreferencesRepository
import com.example.data.local.LocalToolsStore
import com.example.ui.BloxMainScaffold
import com.example.ui.BloxViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.BloxFruitsStockTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureCoilImageLoader()
        enableEdgeToEdge()
        setContent {
            BloxFruitsStockTheme {
                AppNavigation()
            }
        }
    }

    private fun configureCoilImageLoader() {
        Coil.setImageLoader {
            val okHttpClient = OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                        )
                        .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                        .header("Referer", "https://blox-fruits.fandom.com/")
                        .build()
                    chain.proceed(request)
                }
                .build()
            ImageLoader.Builder(applicationContext)
                .okHttpClient(okHttpClient)
                .crossfade(true)
                .respectCacheHeaders(false)
                .build()
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    var user by remember(auth) { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            user = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        user = auth.currentUser
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val activeUser = user
    if (activeUser == null) {
        AuthScreen(
            onAuthSuccess = {
                user = auth.currentUser
            }
        )
    } else {
        val uid = activeUser.uid
        val email = activeUser.email.orEmpty()
        val displayName = activeUser.displayName.orEmpty()

        key(uid) {
            val viewModel: BloxViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        BloxViewModel(
                            stockRepository = BloxStockRepository(),
                            prefsRepository = UserPreferencesRepository(db),
                            communityRepo = CommunityTradeRepository(db),
                            toolsStore = LocalToolsStore(app.applicationContext),
                            alertManager = StockAlertManager(app.applicationContext),
                            currentUserId = uid,
                            userEmail = email,
                            userDisplayName = displayName
                        )
                    }
                }
            )
            BloxMainScaffold(
                viewModel = viewModel,
                currentUserId = uid,
                userEmail = email,
                userName = displayName
            )
        }
    }
}
