package com.example.chat

sealed class Routes(val routes: String){
    object AuthGraph: Routes("auth_graph")
    object MainGraph: Routes("main_graph")

    sealed class Auth(val routes: String){
        object Login: Auth("login")
        object SignUp: Auth("sign_up")
    }
    sealed class Main(val routes: String){
        object Home: Main("home")
        object Chat: Main("chat")
    }
}
