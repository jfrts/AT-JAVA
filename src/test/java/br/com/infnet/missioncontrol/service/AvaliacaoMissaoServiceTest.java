package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {
    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    private Missao missaoValida;

    @BeforeEach
    void setUp() {
        missaoValida = new Missao(
                1L,
                "Missão Válida",
                "Marte",
                2027,
                StatusMissao.PLANEJADA,
                List.of("A1", "A2"),
                "teste@teste.com"
        );
    }

    @Test
    void deveRetornarProntaQuandoCriteriosAtendidos() {
        when(missaoService.buscarPeloId(1L)).thenReturn(missaoValida);
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(1L);
        assertThat(resposta.prontaParaLancamento()).isTrue();
        assertThat(resposta.missaoId()).isEqualTo(1L);
        assertThat(resposta.mensagem()).isEqualTo("Missão pronta para lançamento");
    }

    @Test
    void deveRetornarFalseQdoStatusDiferenteDePlanejada() {
        missaoValida.setStatus(StatusMissao.EM_ANDAMENTO);
        when(missaoService.buscarPeloId(1L)).thenReturn(missaoValida);
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(1L);
        assertThat(resposta.prontaParaLancamento()).isFalse();
        assertThat(resposta.mensagem()).isEqualTo("A missão precisa estar planejada");
    }

    @Test
    void deveRetornarFalseQdoSemTripulante() {
        missaoValida.setTripulantes(List.of());
        when(missaoService.buscarPeloId(1L)).thenReturn(missaoValida);
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(1L);
        assertThat(resposta.prontaParaLancamento()).isFalse();
        assertThat(resposta.mensagem()).isEqualTo("A missão precisa ter ao menos um tripulante");
    }

    @Test
    void deveRetornarFalseQdoAnoForAnteriorAoAtual() {
        missaoValida.setAnoLancamento(Year.now().getValue() - 2);
        when(missaoService.buscarPeloId(1L)).thenReturn(missaoValida);
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(1L);
        assertThat(resposta.prontaParaLancamento()).isFalse();
        assertThat(resposta.mensagem()).isEqualTo("O ano de lançamento não pode estar no passado");
    }

    @Test
    void deveLancarExcecaoQdoMissaoNaoEncontrada() {
        when(missaoService.buscarPeloId(999999999999L)).thenReturn(null);
        assertThatThrownBy(() -> avaliacaoMissaoService.avaliar(999999999999L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Missão não encontrada");
        verify(missaoService).buscarPeloId(999999999999L);
    }

    @Test
    void deveLancarExcecaoParaIdNulo() {
        assertThatThrownBy(() -> avaliacaoMissaoService.avaliar(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O ID da missão deve ser positivo");
        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoParaIdZero() {
        assertThatThrownBy(() -> avaliacaoMissaoService.avaliar(0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O ID da missão deve ser positivo");
        verifyNoInteractions(missaoService);
    }

    @Test
    void deveLancarExcecaoParaIdNegativo() {
        assertThatThrownBy(() -> avaliacaoMissaoService.avaliar(-5L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O ID da missão deve ser positivo");
        verifyNoInteractions(missaoService);
    }
}
