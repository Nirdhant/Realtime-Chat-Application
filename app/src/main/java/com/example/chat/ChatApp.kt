package com.example.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chat.presentation.auth.AuthViewModel
import com.example.chat.presentation.auth.LoginScreen
import com.example.chat.presentation.auth.SignUpScreen
import com.example.chat.presentation.chat.ChatScreen
import com.example.chat.presentation.chat.ChatViewModel
import com.example.chat.presentation.home.HomeScreen
import com.example.chat.presentation.home.HomeViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ChatApp(firebaseAuth: FirebaseAuth){
    val navController = rememberNavController()
    val currentUser= firebaseAuth.currentUser
    val startDestination = if (currentUser!=null) {
            Routes.MainGraph.routes
        }
        else{ Routes.AuthGraph.routes }
    NavHost(navController = navController, startDestination = startDestination) {
        navigation(startDestination= Routes.Auth.Login.routes,route = Routes.AuthGraph.routes){
            composable(Routes.Auth.Login.routes) {backStackEntry->
                val parentEntry = remember(backStackEntry){
                    navController.getBackStackEntry(Routes.AuthGraph.routes)
                }
                val authViewModel:AuthViewModel = hiltViewModel(parentEntry)
                val authState = authViewModel.state.collectAsStateWithLifecycle().value
                LoginScreen(navController,authState,authViewModel::onEvent)
            }
            composable(Routes.Auth.SignUp.routes) {backStackEntry->
                val parentEntry = remember(backStackEntry){
                    navController.getBackStackEntry(Routes.AuthGraph.routes)
                }
                val authViewModel:AuthViewModel = hiltViewModel(parentEntry)
                val authState = authViewModel.state.collectAsStateWithLifecycle().value
                SignUpScreen(navController,authState,authViewModel::onEvent)
            }
        }
        navigation(startDestination= Routes.Main.Home.routes,route = Routes.MainGraph.routes){
           composable(Routes.Main.Home.routes){
               val homeViewModel: HomeViewModel = hiltViewModel()
               val homeState = homeViewModel.state.collectAsStateWithLifecycle().value
               HomeScreen(
                   navController,
                   homeState,
                   homeViewModel::onEvent
               )
           }
            composable(route="{Routes.Main.Chat.routes}/{channelId}/{channelName}",
                arguments = listOf(
                    navArgument("channelId") { type = NavType.StringType },
                    navArgument("channelName") { type = NavType.StringType }
                )
            ){backStackEntry->
                val channelId = backStackEntry.arguments?.getString("channelId") ?: ""
                val channelName = backStackEntry.arguments?.getString("channelName") ?: ""
                val chatViewModel: ChatViewModel = hiltViewModel()
                val chatState = chatViewModel.state.collectAsStateWithLifecycle().value

                ChatScreen(
                    navController,
                    channelId,
                    channelName,
                    chatState,
                    onEvent = chatViewModel::onEvent
                )
            }
        }

    }
}