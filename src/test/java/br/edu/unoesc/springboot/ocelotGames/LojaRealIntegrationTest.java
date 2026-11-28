
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.service.LojaService;

@SpringBootTest
class LojaRealIntegrationTest {

    @Autowired
    private LojaService lojaService;

    @Autowired
    private LojaRepository lojaRepository;

    @Test
    void deveSincronizarLojasReais() {

        long quantidadeAntes = lojaRepository.count();

        int cadastradas = lojaService.sincronizarLojas();

        long quantidadeDepois = lojaRepository.count();

        System.out.println("Lojas antes: " + quantidadeAntes);
        System.out.println("Lojas cadastradas: " + cadastradas);
        System.out.println("Lojas depois: " + quantidadeDepois);

        assertEquals(
                quantidadeAntes + cadastradas,
                quantidadeDepois
        );

        assertTrue(quantidadeDepois > 0);
    }
}
