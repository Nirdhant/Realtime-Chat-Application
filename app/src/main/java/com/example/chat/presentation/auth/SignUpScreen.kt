package com.example.chat.presentation.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.chat.R
import com.example.chat.Routes
import com.example.chat.presentation.auth.utils.CustomOutlinedTextField

@Composable
fun SignUpScreen(navController: NavController,state:AuthState,onEvent: (AuthEvent)->Unit){
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val context= LocalContext.current
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn){
            navController.navigate(Routes.Main.Home.routes){
                popUpTo(Routes.AuthGraph.routes){inclusive=true}
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.shape),
                modifier = Modifier.fillMaxWidth(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth
            )
            Text(
                text = "Sign Up",
                color = MaterialTheme.colorScheme.inverseSurface,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 70.dp),
                fontWeight = FontWeight.SemiBold,
                fontSize = 25.sp
            )
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CustomOutlinedTextField(
                    modifier = Modifier.focusRequester(focusRequester),
                    label = "Name",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }) ,
                    value = state.name,
                    onValueChange = { onEvent(AuthEvent.NameChanged(it))}
                )
                CustomOutlinedTextField(
                    label = "Email",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Email),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }) ,
                    value = state.email,
                    onValueChange = { onEvent(AuthEvent.EmailChanged(it)) }
                )
                CustomOutlinedTextField(
                    label = "Password",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.NumberPassword),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        onEvent(AuthEvent.SignUpClick)

                    }) ,
                    value = state.password,
                    onValueChange = { onEvent(AuthEvent.PasswordChanged(it)) }
                )
                ElevatedButton(
                    shape = ButtonDefaults.filledTonalShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(0.67f),
                    onClick = {
                        onEvent(AuthEvent.SignUpClick)
                    }
                ) {
                    if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp),color = MaterialTheme.colorScheme.onError)
                        else Text("Sign Up", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Text("Already Have Account? ", color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        "Login",
                        modifier = Modifier.clickable {
                            navController.navigate(Routes.Auth.Login.routes){
                                popUpTo(Routes.Auth.SignUp.routes){inclusive= true}
                                onEvent(AuthEvent.OnNavigate)
                            } },
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

}