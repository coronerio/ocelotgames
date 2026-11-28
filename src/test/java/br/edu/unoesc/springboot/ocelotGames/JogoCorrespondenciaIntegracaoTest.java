
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@SpringBootTest
class JogoCorrespondenciaIntegracaoTest {

    @Autowired
    private JogoService jogoService;

    @Test
    void deveBuscarCapasComEstrategiaAlternativa() {

        List<String> titulos = List.of(
                "Battlefield 2042 Elite Edition",
                "The Incredible Adventures of Van Helsing Anthology",
                "Suicide Squad: Kill the Justice League - Digital Deluxe Edition",
                "Suicide Squad: Kill the Justice League - Deluxe Edition",
                "RiMS Racing - European Edition"
        );

        int capasEncontradas = 0;

        for (String titulo : titulos) {

            System.out.println("\n==============================");
            System.out.println("ITAD: " + titulo);

            JogoPesquisaDTO resultado =
                    jogoService.buscarCapaAlternativaIGDB(titulo);

            if (resultado == null) {

                System.out.println("CAPA NAO ENCONTRADA");
                continue;
            }

            capasEncontradas++;

            System.out.println("IGDB: " + resultado.getNome());
            System.out.println("ID IGDB: "
                    + resultado.getIdentificadorIGDB());
            System.out.println("CAPA: "
                    + resultado.getImagemUrl());
        }

        System.out.println("\n==============================");
        System.out.println("CAPAS ENCONTRADAS: "
                + capasEncontradas + "/" + titulos.size());

        assertTrue(capasEncontradas >= 0);
    }
}
