package br.com.palpitou.service;

import br.com.palpitou.dto.request.PagamentoRequest;
import br.com.palpitou.dto.response.PagamentoResponse;
import br.com.palpitou.dto.putRequest.PutRequestPagamento;
import br.com.palpitou.dto.putResponse.PutResponsePagamento;
import br.com.palpitou.entity.Bolao;
import br.com.palpitou.entity.Pagamento;
import br.com.palpitou.entity.User;
import br.com.palpitou.exception.ResourceNotFoundException;
import br.com.palpitou.mapper.PagamentoMapper;
import br.com.palpitou.repository.BolaoRepository;
import br.com.palpitou.repository.PagamentoRepository;
import br.com.palpitou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final UserRepository userRepository;
    private final BolaoRepository bolaoRepository;
    private final PagamentoMapper pagamentoMapper;

    // =========================
    // Métodos auxiliares
    // =========================

    private User buscarUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User não encontrado!"));
    }

    private Pagamento buscarPagamento(Long id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pagamento não encontrado!"));
    }

    private Bolao buscarBolao(Long id) {
        return bolaoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Bolão não encontrado!"));
    }

    // =========================
    // CRUD
    // =========================

    public PagamentoResponse salvar(PagamentoRequest request) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User userAuth =
                (User) authentication.getPrincipal();

       Bolao bolao =
               buscarBolao(request.bolaoId());

        Pagamento pagamento = pagamentoMapper.toEntity(
                request,
                userAuth,
                bolao
        );

        Pagamento pagamentoSalvo =
                pagamentoRepository.save(pagamento);

        return pagamentoMapper.toResponse(pagamentoSalvo);
    }

    public PagamentoResponse buscar(Long id) {
        Pagamento pagamento = buscarPagamento(id);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User userAuth = (User) authentication.getPrincipal();

        if (!pagamento.getUser().getId().equals(userAuth.getId())) {
            throw new ResourceNotFoundException("Pagamento não encontrado!");
        }

        return pagamentoMapper.toResponse(pagamento);
    }

    public List<PagamentoResponse> listarTodos(){
        List<Pagamento> pagamentos =
                pagamentoRepository.findAll();

        List<PagamentoResponse> response =
                pagamentos.stream().map(pagamentoMapper::toResponse)
                        .toList();

        return response;
    }

    public PutResponsePagamento update(Long id, PutRequestPagamento put) {

        Pagamento pagamentoBd = buscarPagamento(id);

        pagamentoBd.alterarDados
                (put.status());

        Pagamento pagamentoUpdated =
                pagamentoRepository.save(pagamentoBd);

                return pagamentoMapper.toPut(pagamentoUpdated);
    }

    public  void delete(Long id) {
        Pagamento pagamentoBd = buscarPagamento(id);
        pagamentoRepository.delete(pagamentoBd);
    }

    // =========================
    // Regras de negócio
    // =========================

}
