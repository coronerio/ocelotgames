
package br.edu.unoesc.springboot.ocelotGames.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.LojaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;

/**
 * Sincroniza o cadastro local de lojas com a ITAD.
 */
@Service
public class LojaService {

    private final LojaRepository lojaRepository;
    private final IsThereAnyDealProvider isThereAnyDealProvider;

    public LojaService(
            LojaRepository lojaRepository,
            IsThereAnyDealProvider isThereAnyDealProvider) {

        this.lojaRepository = lojaRepository;
        this.isThereAnyDealProvider = isThereAnyDealProvider;
    }

    /**
     * Cadastra as lojas da ITAD que ainda não existem no banco de dados.
     *
     * @return quantidade de novas lojas cadastradas
     */
    @Transactional
    public int sincronizarLojas() {

        List<LojaPesquisaITADDTO> lojasITAD =
                isThereAnyDealProvider.buscarLojas();

        if (lojasITAD == null) {
            throw new IllegalStateException(
                    "Não foi possível obter as lojas da ITAD."
            );
        }

        int quantidadeCadastrada = 0;

        for (LojaPesquisaITADDTO lojaITAD : lojasITAD) {

            if (lojaITAD == null
                    || lojaITAD.getId() == null
                    || lojaITAD.getTitle() == null
                    || lojaITAD.getTitle().isBlank()) {
                continue;
            }

            String identificadorExterno =
                    lojaITAD.getId().toString();

            if (lojaRepository
                    .findByIdentificadorExterno(identificadorExterno)
                    .isPresent()) {
                continue;
            }

            Loja loja = new Loja();

            loja.setIdentificadorExterno(identificadorExterno);
            loja.setNome(lojaITAD.getTitle());
            loja.setAtivo(true);

            lojaRepository.save(loja);

            quantidadeCadastrada++;
        }

        return quantidadeCadastrada;
    }
}
