
package br.com.chamados.integration.microsoft;

import br.com.chamados.model.enums.NivelUrgencia;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

@Component
public class JotformEmailParser {

    public DadosChamado extrairDados(String html) {

        Document documento = Jsoup.parse(html);

        String nome = buscarValor(documento, "Nome");
        String setor = buscarValor(documento, "Setor");
        String urgencia = buscarValor(documento, "Nível de urgência");
        String tipoProblema = buscarValor(documento, "Motivo do atendimento");

        return new DadosChamado(
                nome,
                setor,
                converterUrgencia(urgencia),
                tipoProblema
        );
    }

    private String buscarValor(Document documento, String pergunta) {

        String perguntaNormalizada = normalizar(pergunta);

        for (Element linha : documento.select("tr")) {

            Element colunaPergunta = linha.selectFirst("td[id^=question_]");
            Element colunaValor = linha.selectFirst("td[id^=value_]");

            if (colunaPergunta == null || colunaValor == null) {
                continue;
            }

            if (normalizar(colunaPergunta.text()).equals(perguntaNormalizada)) {
                return colunaValor.text().trim();
            }
        }

        throw new IllegalArgumentException(
                "Campo não encontrado no e-mail: " + pergunta
        );
    }

    private NivelUrgencia converterUrgencia(String valor) {

        return switch (normalizar(valor)) {
            case "baixa" -> NivelUrgencia.BAIXO;
            case "media" -> NivelUrgencia.MEDIA;
            case "urgente" -> NivelUrgencia.URGENTE;
            default -> throw new IllegalArgumentException(
                    "Nível de urgência não reconhecido: " + valor
            );
        };
    }

    private String normalizar(String texto) {

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    public record DadosChamado(
            String nomePessoa,
            String setorPessoa,
            NivelUrgencia nivelUrgencia,
            String tipoProblema
    ) {}
}
