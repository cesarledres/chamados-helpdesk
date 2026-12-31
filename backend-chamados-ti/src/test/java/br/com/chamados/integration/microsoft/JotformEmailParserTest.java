
package br.com.chamados.integration.microsoft;

import br.com.chamados.model.enums.NivelUrgencia;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JotformEmailParserTest {

    private final JotformEmailParser parser = new JotformEmailParser();

    @Test
    void deveExtrairDadosDoEmailJotform() {

        String html = """
            <table>
                <tr>
                    <td id="question_3">Nome</td>
                    <td id="value_3">João da Silva</td>
                </tr>
                <tr>
                    <td id="question_4">Setor</td>
                    <td id="value_4">Financeiro</td>
                </tr>
                <tr>
                    <td id="question_5">Nível de urgência</td>
                    <td id="value_5">Média</td>
                </tr>
                <tr>
                    <td id="question_6">Motivo do atendimento</td>
                    <td id="value_6">Impressora</td>
                </tr>
            </table>
            """;

        JotformEmailParser.DadosChamado resultado =
                parser.extrairDados(html);

        assertEquals("João da Silva", resultado.nomePessoa());
        assertEquals("Financeiro", resultado.setorPessoa());
        assertEquals(NivelUrgencia.MEDIA, resultado.nivelUrgencia());
        assertEquals("Impressora", resultado.tipoProblema());
    }
}
