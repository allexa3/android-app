package com.example.androidproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.androidproject.authScreen.AuthScreen
import com.example.androidproject.authScreen.AuthViewModel
import com.example.androidproject.chatScreen.ChatScreen
import com.example.androidproject.chatScreen.ChatViewModel
import com.example.androidproject.tripsScreen.TripsScreen
import com.example.androidproject.tripsScreen.TripsViewModel
import com.example.androidproject.ui.theme.AndroidProjectTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val tripsViewModel: TripsViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndroidProjectTheme(darkTheme = false) {
                var isChatOpen by remember { mutableStateOf(false) }

                if (authViewModel.isAuthenticated) {
                    if (isChatOpen) {
                        BackHandler {
                            isChatOpen = false
                        }
                        ChatScreen(
                            username = authViewModel.username, // Adjust to match your AuthViewModel field
                            onNavigateBack = { isChatOpen = false },
                            chatViewModel = chatViewModel
                        )
                    } else {
                        TripsScreen(
                            viewModel = tripsViewModel,
                            onSignOut = {
                                isChatOpen = false
                                authViewModel.signOut()
                            },
                            onOpenChat = { isChatOpen = true }
                        )
                    }
                } else {
                    AuthScreen(viewModel = authViewModel)
                }
            }
        }
    }
}