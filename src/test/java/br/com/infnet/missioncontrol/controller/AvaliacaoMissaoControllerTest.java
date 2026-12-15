package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void deveRetornarStatus200QuandoAvaliacaoVerdadeira() throws Exception {
        Long id = 1L;
        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(
                id,
                true,
                "Missão pronta para o lançamento"
        );
        when(avaliacaoMissaoService.avaliar(id)).thenReturn(resposta);
        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(id))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para o lançamento"));
        verify(avaliacaoMissaoService).avaliar(id);
    }

    @Test
    void deveRetornar200QuandoAvaliacaoFalsa() throws Exception {
        Long id = 2L;
        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(
                id,
                false,
                "A missão precisa estar planejada"
        );
        when(avaliacaoMissaoService.avaliar(id)).thenReturn(resposta);
        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(id))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão precisa estar planejada"));
        verify(avaliacaoMissaoService).avaliar(id);
    }

    @Test
    void deveRetornar400QuandoIdInvalido() throws Exception {
        Long idInvalido = 0L;
        String mensagemErro = "O ID da missão deve ser positivo";
        when(avaliacaoMissaoService.avaliar(idInvalido)).thenThrow(new IllegalArgumentException(mensagemErro));
        mockMvc.perform(get("/avaliacoes/missoes/{id}", idInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(mensagemErro));
        verify(avaliacaoMissaoService).avaliar(idInvalido);
    }

    @Test
    void deveRetornar404QuandoMissaoNaoEncontrada() throws Exception {
        Long idInexistente = 9999999L;
        String mensagemErro = "Missão não encontrada";
        when(avaliacaoMissaoService.avaliar(idInexistente))
                .thenThrow(new NoSuchElementException(mensagemErro));
        mockMvc.perform(get("/avaliacoes/missoes/{id}", idInexistente))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(mensagemErro));
    }
}
