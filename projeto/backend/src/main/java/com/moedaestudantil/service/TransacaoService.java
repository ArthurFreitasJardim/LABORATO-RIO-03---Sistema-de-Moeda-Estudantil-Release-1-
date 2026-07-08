package com.moedaestudantil.service;

import com.moedaestudantil.dto.ResgateDTO;
import com.moedaestudantil.dto.TransacaoDTO;
import com.moedaestudantil.dto.TransferenciaDTO;
import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.EmpresaParceira;
import com.moedaestudantil.model.Professor;
import com.moedaestudantil.model.Transacao;
import com.moedaestudantil.model.Usuario;
import com.moedaestudantil.model.Vantagem;
import com.moedaestudantil.repository.AlunoRepository;
import com.moedaestudantil.repository.ProfessorRepository;
import com.moedaestudantil.repository.TransacaoRepository;
import com.moedaestudantil.repository.UsuarioRepository;
import com.moedaestudantil.repository.VantagemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransacaoService {

    @Autowired
    private TransacaoRepository transacaoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private VantagemRepository vantagemRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailTemplateService emailTemplateService;

    @Transactional
    public TransacaoDTO transferirMoedas(Long professorId, TransferenciaDTO dto) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado"));

        Aluno aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        if (professor.getSaldoMoedas().compareTo(dto.getValor()) < 0) {
            throw new RuntimeException("Saldo insuficiente");
        }

        professor.setSaldoMoedas(professor.getSaldoMoedas().subtract(dto.getValor()));
        aluno.setSaldoMoedas(aluno.getSaldoMoedas().add(dto.getValor()));

        professorRepository.save(professor);
        alunoRepository.save(aluno);

        Transacao transacao = new Transacao();
        transacao.setRemetente(professor);
        transacao.setDestinatario(aluno);
        transacao.setValor(dto.getValor());
        transacao.setMotivo(dto.getMotivo());
        transacao.setDataTransacao(LocalDateTime.now());

        transacaoRepository.save(transacao);

        String mensagemAluno = emailTemplateService.criarEmailRecebimentoMoedas(
                aluno,
                professor,
                dto.getValor(),
                dto.getMotivo()
        );

        emailService.enviarEmail(
                aluno.getEmail(),
                "Você recebeu novas moedas!",
                mensagemAluno
        );

        String mensagemProfessor = emailTemplateService.criarEmailConfirmacaoEnvio(
                professor,
                aluno,
                dto.getValor(),
                dto.getMotivo()
        );

        emailService.enviarEmail(
                professor.getEmail(),
                "Confirmação de Envio de Moedas",
                mensagemProfessor
        );

        return convertToDTO(transacao);
    }

    @Transactional
    public TransacaoDTO resgatarVantagem(Long alunoId, ResgateDTO dto) {
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        Vantagem vantagem = vantagemRepository.findById(dto.getVantagemId())
                .orElseThrow(() -> new RuntimeException("Vantagem não encontrada"));

        EmpresaParceira empresa = vantagem.getEmpresaParceira();

        if (aluno.getSaldoMoedas().compareTo(vantagem.getCusto()) < 0) {
            throw new RuntimeException("Saldo insuficiente para resgatar esta vantagem");
        }

        aluno.setSaldoMoedas(aluno.getSaldoMoedas().subtract(vantagem.getCusto()));
        alunoRepository.save(aluno);

        Transacao transacao = new Transacao();
        transacao.setRemetente(aluno);
        transacao.setDestinatario(empresa);
        transacao.setValor(vantagem.getCusto());
        transacao.setMotivo("Resgate da vantagem: " + vantagem.getNome());
        transacao.setVantagem(vantagem);
        transacao.setDataTransacao(LocalDateTime.now());

        String cupom = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        transacao.setCupom(cupom);

        transacaoRepository.save(transacao);

        String mensagemAluno = emailTemplateService.criarEmailCupomAluno(
                aluno,
                vantagem,
                cupom
        );

        emailService.enviarEmail(
                aluno.getEmail(),
                "Resgate de Vantagem - Cupom",
                mensagemAluno
        );

        String mensagemEmpresa = emailTemplateService.criarEmailCupomEmpresa(
                empresa,
                aluno,
                vantagem,
                cupom
        );

        emailService.enviarEmail(
                empresa.getEmail(),
                "Nova Vantagem Resgatada",
                mensagemEmpresa
        );

        return convertToDTO(transacao);
    }

    public List<TransacaoDTO> listarExtrato(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        List<Transacao> transacoes = transacaoRepository
                .findByRemetenteIdOrDestinatarioIdOrderByDataTransacaoDesc(usuarioId, usuarioId);

        return transacoes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TransacaoDTO convertToDTO(Transacao transacao) {
        TransacaoDTO dto = new TransacaoDTO();

        dto.setId(transacao.getId());
        dto.setRemetenteId(transacao.getRemetente().getId());
        dto.setRemetenteNome(transacao.getRemetente().getNome());
        dto.setDestinatarioId(transacao.getDestinatario().getId());
        dto.setDestinatarioNome(transacao.getDestinatario().getNome());
        dto.setValor(transacao.getValor());
        dto.setMotivo(transacao.getMotivo());
        dto.setDataTransacao(transacao.getDataTransacao());

        if (transacao.getVantagem() != null) {
            dto.setVantagemId(transacao.getVantagem().getId());
            dto.setVantagemNome(transacao.getVantagem().getNome());
        }

        dto.setCupom(transacao.getCupom());

        return dto;
    }
}