package com.example.vkusmobile

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vkusmobile.ui.theme.VkusMobileTheme
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import retrofit2.HttpException

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "VkusMobile"
        private const val SERVER_CLIENT_ID =
            "217564664347-5usdn2u4jl2fd1cvg9023s7qeg3ql5ln.apps.googleusercontent.com"

        const val ORDER_READY_CHANNEL_ID = "vkus_order_ready_channel"
        private const val ORDER_READY_CHANNEL_NAME = "Готовность заказов"
        private const val BLOCKED_ACCOUNT_MESSAGE =
            "Ваш аккаунт заблокирован. Обратитесь к администратору."
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Без разрешения системные уведомления не будут показаны",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()

        setContent {
            VkusMobileTheme {
                val viewModel: MainViewModel = viewModel()

                LaunchedEffect(viewModel.isLoggedIn) {
                    if (viewModel.isLoggedIn) {
                        ensureNotificationPermission()
                    }
                }

                VkusApp(
                    viewModel = viewModel,
                    onGoogleLoginClick = {
                        viewModel.clearLoginError()

                        signInWithGoogle(
                            onLoginSuccess = { token, me ->
                                viewModel.onLoginSuccess(token, me)
                                ensureNotificationPermission()
                            },
                            onLoginError = viewModel::showLoginError
                        )
                    },
                    onFakeLoginClick = {
                        viewModel.clearLoginError()

                        authOnBackend(
                            idToken = "fake-token",
                            onLoginSuccess = { token, me ->
                                viewModel.onLoginSuccess(token, me)
                                ensureNotificationPermission()
                            },
                            onLoginError = viewModel::showLoginError
                        )
                    }
                )
            }
        }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = getSystemService(NotificationManager::class.java) ?: return
        val existing = manager.getNotificationChannel(ORDER_READY_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            ORDER_READY_CHANNEL_ID,
            ORDER_READY_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления о готовности заказов"
        }

        manager.createNotificationChannel(channel)
    }

    private fun signInWithGoogle(
        onLoginSuccess: (String, MobileUserDto) -> Unit,
        onLoginError: (String) -> Unit
    ) {
        val credentialManager = CredentialManager.create(this)

        val googleOption = GetSignInWithGoogleOption.Builder(SERVER_CLIENT_ID)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@MainActivity,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleCredential.idToken

                    authOnBackend(
                        idToken = idToken,
                        onLoginSuccess = onLoginSuccess,
                        onLoginError = onLoginError
                    )
                } else {
                    val message = "Не удалось получить данные Google-аккаунта"

                    onLoginError(message)

                    Toast.makeText(
                        this@MainActivity,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Google sign-in error", e)

                val message = "Ошибка входа через Google. Попробуйте ещё раз."

                onLoginError(message)

                Toast.makeText(
                    this@MainActivity,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun authOnBackend(
        idToken: String,
        onLoginSuccess: ((String, MobileUserDto) -> Unit)? = null,
        onLoginError: ((String) -> Unit)? = null
    ) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.api.authWithGoogleRaw(
                    GoogleTokenRequest(idToken)
                )

                if (!response.isSuccessful) {
                    val errorText = try {
                        response.errorBody()?.string().orEmpty()
                    } catch (_: Exception) {
                        ""
                    }

                    val message = resolveAuthErrorMessage(
                        code = response.code(),
                        errorText = errorText
                    )

                    onLoginError?.invoke(message)

                    Toast.makeText(
                        this@MainActivity,
                        message,
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                val authResponse = response.body()
                    ?: throw Exception("Пустой ответ от backend")

                if (isBlockedUserStatus(authResponse.user.status)) {
                    onLoginError?.invoke(BLOCKED_ACCOUNT_MESSAGE)

                    Toast.makeText(
                        this@MainActivity,
                        BLOCKED_ACCOUNT_MESSAGE,
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                val me = ApiClient.api.getMe("Bearer ${authResponse.accessToken}")

                if (isBlockedUserStatus(me.status)) {
                    onLoginError?.invoke(BLOCKED_ACCOUNT_MESSAGE)

                    Toast.makeText(
                        this@MainActivity,
                        BLOCKED_ACCOUNT_MESSAGE,
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }

                onLoginSuccess?.invoke(authResponse.accessToken, me)

                Toast.makeText(
                    this@MainActivity,
                    "Успешный вход: ${me.fullName}",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Log.e(TAG, "Backend auth error", e)

                val message = if (isBlockedAuthException(e)) {
                    BLOCKED_ACCOUNT_MESSAGE
                } else {
                    "Ошибка входа. Проверьте Google-аккаунт и попробуйте ещё раз."
                }

                onLoginError?.invoke(message)

                Toast.makeText(
                    this@MainActivity,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun resolveAuthErrorMessage(
        code: Int,
        errorText: String
    ): String {
        return when {
            isBlockedAuthError(code, errorText) -> {
                BLOCKED_ACCOUNT_MESSAGE
            }

            code == 429 -> {
                "Слишком много попыток входа. Попробуйте позже."
            }

            code == 401 -> {
                "Не удалось подтвердить Google-аккаунт. Попробуйте войти ещё раз."
            }

            else -> {
                "Ошибка входа. Проверьте Google-аккаунт и попробуйте ещё раз."
            }
        }
    }

    private fun isBlockedAuthException(error: Throwable): Boolean {
        if (error is HttpException) {
            val errorText = try {
                error.response()?.errorBody()?.string().orEmpty()
            } catch (_: Exception) {
                ""
            }

            return isBlockedAuthError(error.code(), errorText)
        }

        val message = error.message.orEmpty()

        return message.contains("blocked", ignoreCase = true)
                || message.contains("user_blocked", ignoreCase = true)
                || message.contains("USER_BLOCKED", ignoreCase = true)
                || message.contains("заблок", ignoreCase = true)
    }

    private fun isBlockedAuthError(
        code: Int,
        errorText: String
    ): Boolean {
        if (code != 403) {
            return false
        }

        return errorText.contains("blocked", ignoreCase = true)
                || errorText.contains("user_blocked", ignoreCase = true)
                || errorText.contains("USER_BLOCKED", ignoreCase = true)
                || errorText.contains("заблок", ignoreCase = true)
                || errorText.isBlank()
    }

    private fun isBlockedUserStatus(status: String?): Boolean {
        return status.equals("blocked", ignoreCase = true)
    }
}
