package com.example.educatech.auth

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.provider.OpenableColumns
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.io.File

/**
 * Confirmação biométrica do cadastro de professor.
 * O aplicativo NÃO tem acesso à digital ou ao rosto: o Android faz a verificação
 * e devolve apenas "sucesso" ou "falha".
 */
object BiometricHelper {

    private const val AUTHENTICATORS =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK

    /** Devolve null se a biometria pode ser usada, ou a mensagem explicando por que não. */
    fun unavailableReason(context: Context): String? =
        when (BiometricManager.from(context).canAuthenticate(AUTHENTICATORS)) {
            BiometricManager.BIOMETRIC_SUCCESS -> null
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                "Nenhuma biometria cadastrada no aparelho. Cadastre uma digital nas configurações do Android."
            else -> "Este aparelho não tem biometria disponível."
        }

    fun authenticate(
        activity: FragmentActivity,
        onResult: (success: Boolean, message: String?) -> Unit
    ) {
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onResult(true, null)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onResult(false, "Biometria não confirmada: $errString")
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Confirme sua identidade")
            .setSubtitle("Use a biometria do aparelho para concluir o cadastro de professor")
            .setNegativeButtonText("Cancelar")
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
        prompt.authenticate(info)
    }
}

/**
 * O diploma fica guardado apenas no armazenamento interno do aplicativo, no aparelho.
 * Na nuvem, o perfil registra somente o nome do arquivo anexado.
 */
object DiplomaStorage {

    fun saveLocalCopy(context: Context, uri: Uri): String? {
        return try {
            val name = displayName(context, uri) ?: "diploma"
            val dir = File(context.filesDir, "diplomas").apply { mkdirs() }
            val target = File(dir, name)
            val input = context.contentResolver.openInputStream(uri)
            if (input == null) {
                null
            } else {
                input.use { stream -> target.outputStream().use { output -> stream.copyTo(output) } }
                name
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun displayName(context: Context, uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}

fun Context.findFragmentActivity(): FragmentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is FragmentActivity) return current
        current = current.baseContext
    }
    return null
}
