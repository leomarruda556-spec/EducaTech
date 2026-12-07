package com.example.educatech

import com.example.educatech.data.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testes de unidade das regras de validação dos formulários. */
class ValidatorsTest {

    // ---------- CPF ----------
    @Test fun cpfValidoComPontuacao() = assertTrue(Validators.isValidCpf("529.982.247-25"))
    @Test fun cpfValidoSomenteNumeros() = assertTrue(Validators.isValidCpf("11144477735"))
    @Test fun cpfComDigitoVerificadorErrado() = assertFalse(Validators.isValidCpf("52998224724"))
    @Test fun cpfComTodosDigitosIguais() = assertFalse(Validators.isValidCpf("11111111111"))
    @Test fun cpfCurto() = assertFalse(Validators.isValidCpf("1234567890"))
    @Test fun cpfLongo() = assertFalse(Validators.isValidCpf("529982247250"))
    @Test fun cpfVazioTemMensagem() = assertEquals("Informe o CPF.", Validators.cpfError(""))
    @Test fun cpfComMenosDigitosTemMensagem() =
        assertEquals("O CPF deve ter 11 dígitos.", Validators.cpfError("123"))
    @Test fun cpfInvalidoTemMensagem() = assertEquals("CPF inválido.", Validators.cpfError("52998224724"))
    @Test fun cpfValidoSemErro() = assertNull(Validators.cpfError("52998224725"))

    // ---------- E-mail ----------
    @Test fun emailValido() = assertNull(Validators.emailError("aluno@educatech.com"))
    @Test fun emailComEspacosNasPontas() = assertNull(Validators.emailError("  aluno@educatech.com  "))
    @Test fun emailVazio() = assertEquals("Informe o e-mail.", Validators.emailError(" "))
    @Test fun emailSemArroba() = assertNotNull(Validators.emailError("aluno.educatech.com"))
    @Test fun emailSemDominio() = assertNotNull(Validators.emailError("aluno@"))

    // ---------- Senhas ----------
    @Test fun senhaDeLoginVazia() = assertEquals("Informe a senha.", Validators.loginPasswordError(""))
    @Test fun senhaDeLoginPreenchida() = assertNull(Validators.loginPasswordError("x"))
    @Test fun senhaNovaCurta() = assertNotNull(Validators.newPasswordError("abc12"))
    @Test fun senhaNovaSemNumero() = assertNotNull(Validators.newPasswordError("abcdefgh"))
    @Test fun senhaNovaSemLetra() = assertNotNull(Validators.newPasswordError("12345678"))
    @Test fun senhaNovaValida() = assertNull(Validators.newPasswordError("educa2026"))
    @Test fun confirmacaoDiferente() =
        assertEquals("As senhas não conferem.", Validators.confirmPasswordError("educa2026", "educa2025"))
    @Test fun confirmacaoVazia() = assertEquals("Confirme a senha.", Validators.confirmPasswordError("a", ""))
    @Test fun confirmacaoIgual() = assertNull(Validators.confirmPasswordError("educa2026", "educa2026"))

    // ---------- Nomes ----------
    @Test fun nomeVazio() = assertEquals("Informe seu nome.", Validators.nameError("  "))
    @Test fun nomeCurto() = assertNotNull(Validators.nameError("Al"))
    @Test fun nomeValido() = assertNull(Validators.nameError("Ana"))
    @Test fun nomeCompletoSemSobrenome() =
        assertEquals("Informe nome e sobrenome.", Validators.fullNameError("Maria"))
    @Test fun nomeCompletoValido() = assertNull(Validators.fullNameError("Maria Souza"))

    // ---------- Campos do professor ----------
    @Test fun campoObrigatorioVazio() =
        assertEquals("Informe a instituição.", Validators.requiredError(" ", "a instituição"))
    @Test fun referenciasVazias() = assertNotNull(Validators.referencesError(""))
    @Test fun referenciasPreenchidas() = assertNull(Validators.referencesError("http://lattes.cnpq.br/123"))
    @Test fun somenteDigitos() = assertEquals("52998224725", Validators.onlyDigits("529.982.247-25"))
}
