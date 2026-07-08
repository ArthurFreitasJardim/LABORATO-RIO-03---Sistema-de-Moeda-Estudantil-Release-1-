package com.moedaestudantil.service;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.EmpresaParceira;
import com.moedaestudantil.model.Professor;
import com.moedaestudantil.model.Vantagem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class EmailTemplateService {

    public String criarEmailRecebimentoMoedas(
            Aluno aluno,
            Professor professor,
            BigDecimal valor,
            String motivo
    ) {
        String conteudo = String.format("""
                <p>Olá %s,</p>
                <p>Você recebeu <strong>%s moedas</strong> do professor <strong>%s</strong>.</p>
                <p><strong>Motivo:</strong> %s</p>
                """,
                aluno.getNome(),
                valor,
                professor.getNome(),
                motivo
        );

        return aplicarLayoutPadrao(conteudo);
    }

    public String criarEmailConfirmacaoEnvio(
            Professor professor,
            Aluno aluno,
            BigDecimal valor,
            String motivo
    ) {
        String conteudo = String.format("""
                <p>Olá %s,</p>
                <p>Você enviou <strong>%s moedas</strong> para o aluno <strong>%s</strong>.</p>
                <p><strong>Motivo:</strong> %s</p>
                """,
                professor.getNome(),
                valor,
                aluno.getNome(),
                motivo
        );

        return aplicarLayoutPadrao(conteudo);
    }

    public String criarEmailCupomAluno(
            Aluno aluno,
            Vantagem vantagem,
            String cupom
    ) {
        String conteudo = String.format("""
                <h3>Resgate efetuado com sucesso!</h3>
                <p>Olá %s,</p>
                <p>Você resgatou a vantagem <strong>%s</strong> com sucesso.</p>
                <p>Seu código de cupom é: <strong>%s</strong></p>
                <p>Apresente este código no estabelecimento.</p>
                """,
                aluno.getNome(),
                vantagem.getNome(),
                cupom
        );

        return aplicarLayoutPadrao(conteudo);
    }

    public String criarEmailCupomEmpresa(
            EmpresaParceira empresa,
            Aluno aluno,
            Vantagem vantagem,
            String cupom
    ) {
        String conteudo = String.format("""
                <h3>Nova vantagem resgatada</h3>
                <p>Olá %s,</p>
                <p>A vantagem <strong>%s</strong> foi resgatada pelo aluno <strong>%s</strong>.</p>
                <p>Código do cupom para conferência: <strong>%s</strong></p>
                """,
                empresa.getNome(),
                vantagem.getNome(),
                aluno.getNome(),
                cupom
        );

        return aplicarLayoutPadrao(conteudo);
    }

    private String aplicarLayoutPadrao(String conteudo) {
        return """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <h2>Moeda Estudantil</h2>
                    %s
                    <p>Este é um e-mail automático. Por favor, não responda.</p>
                </div>
                """.formatted(conteudo);
    }
}