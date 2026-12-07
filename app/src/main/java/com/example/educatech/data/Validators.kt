package com.example.educatech.data

/**
 * Regras de validação dos formulários (login, cadastro de aluno e de professor).
 * Ficam em Kotlin puro, sem dependência do Android, para serem testadas
 * com testes de unidade (ValidatorsTest).
 * Cada função devolve a mensagem de erro, ou null quando o valor é válido.
 */
object Validators {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    const val MIN_PASSWORD_LENGTH = 8
    const val MIN_NAME_LENGTH = 3

    fun onlyDigits(value: String): String = value.filter { it.isDigit() }

    fun emailError(email: String): String? = when {
        email.isBlank() -> "Informe o e-mail."
        !EMAIL_REGEX.matches(email.trim()) -> "E-mail em formato inválido."
        else -> null
    }

    /** Senha para login: só precisa estar preenchida. */
    fun loginPasswordError(password: String): String? =
        if (password.isEmpty()) "Informe a senha." else null

    /** Senha para criar conta: mínimo de 8 caracteres, com letras e números. */
    fun newPasswordError(password: String): String? = when {
        password.isEmpty() -> "Informe a senha."
        password.length < MIN_PASSWORD_LENGTH ->
            "A senha deve ter pelo menos $MIN_PASSWORD_LENGTH caracteres."
        !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
            "A senha deve ter letras e números."
        else -> null
    }

    fun confirmPasswordError(password: String, confirmation: String): String? = when {
        confirmation.isEmpty() -> "Confirme a senha."
        password != confirmation -> "As senhas não conferem."
        else -> null
    }

    /** Nome do aluno: pelo menos 3 caracteres. */
    fun nameError(name: String): String? = when {
        name.isBlank() -> "Informe seu nome."
        name.trim().length < MIN_NAME_LENGTH ->
            "O nome deve ter pelo menos $MIN_NAME_LENGTH caracteres."
        else -> null
    }

    /** Nome do professor: nome e sobrenome. */
    fun fullNameError(name: String): String? {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            name.isBlank() -> "Informe o nome completo."
            parts.size < 2 -> "Informe nome e sobrenome."
            else -> null
        }
    }

    /**
     * Valida o formato do CPF pelos dígitos verificadores.
     * Observação: isto confirma apenas que o número é bem formado,
     * não que o CPF exista ou pertença à pessoa.
     */
    fun isValidCpf(cpf: String): Boolean {
        val digits = onlyDigits(cpf)
        if (digits.length != 11) return false
        if (digits.all { it == digits[0] }) return false
        val numbers = digits.map { it - '0' }

        var sum = 0
        for (i in 0..8) sum += numbers[i] * (10 - i)
        var check = (sum * 10) % 11
        if (check == 10) check = 0
        if (check != numbers[9]) return false

        sum = 0
        for (i in 0..9) sum += numbers[i] * (11 - i)
        check = (sum * 10) % 11
        if (check == 10) check = 0
        return check == numbers[10]
    }

    fun cpfError(cpf: String): String? = when {
        cpf.isBlank() -> "Informe o CPF."
        onlyDigits(cpf).length != 11 -> "O CPF deve ter 11 dígitos."
        !isValidCpf(cpf) -> "CPF inválido."
        else -> null
    }

    fun requiredError(value: String, fieldLabel: String): String? =
        if (value.isBlank()) "Informe $fieldLabel." else null

    fun referencesError(value: String): String? =
        if (value.isBlank()) {
            "Informe ao menos uma referência acadêmica (link do Lattes, ORCID ou artigo)."
        } else {
            null
        }
}
