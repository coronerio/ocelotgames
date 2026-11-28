
package br.edu.unoesc.springboot.ocelotGames.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.edu.unoesc.springboot.ocelotGames.dto.ItemListaDesejosDTO;
import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import jakarta.transaction.Transactional;

/**
 * Gerencia a inclusão, remoção e consulta de jogos na lista de desejos.
 */
@Service
public class ItemListaDesejosService {

    private final ItemListaDesejosRepository itemListaDesejosRepository;
    private final JogoService jogoService;
    private final JogoRepository jogoRepository;
    private final UsuarioRepository usuarioRepository;

    public ItemListaDesejosService(
            ItemListaDesejosRepository itemListaDesejosRepository,
            JogoService jogoService,
            JogoRepository jogoRepository,
            UsuarioRepository usuarioRepository) {

        this.itemListaDesejosRepository = itemListaDesejosRepository;
        this.jogoService = jogoService;
        this.jogoRepository = jogoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private ItemListaDesejosDTO converterParaDTO(ItemListaDesejos item) {

        return new ItemListaDesejosDTO(
                item.getId(),
                item.getJogo().getId(),
                item.getJogo().getIdentificadorIGDB(),
                item.getJogo().getIdentificadorITAD(),
                item.getJogo().getNome(),
                item.getJogo().getImagemURL(),
                item.getDataAdicao()
        );
    }

    /**
     * Adiciona um jogo à lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     */
    @Transactional
    public void adicionarJogo(Long usuarioId, Long identificadorIGDB) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException(
                        "Usuário não encontrado."));

        Jogo jogo = jogoService.obterOuCadastrarJogo(identificadorIGDB)
                .orElseThrow(() -> new RuntimeException(
                        "Jogo não encontrado."));

        if (jogo.getIdentificadorITAD() == null
                || jogo.getIdentificadorITAD().isBlank()) {

            throw new IllegalStateException(
                    "Não é possível adicionar à lista de desejos "
                    + "um jogo sem correspondência ITAD.");
        }

        if (itemListaDesejosRepository.existsByUsuarioIdAndJogoId(
                usuarioId, jogo.getId())) {

            throw new RuntimeException(
                    "Item da lista de desejos já cadastrado.");
        }

        ItemListaDesejos itemListaDesejos = new ItemListaDesejos();

        itemListaDesejos.setJogo(jogo);
        itemListaDesejos.setUsuario(usuario);
        itemListaDesejos.setDataAdicao(LocalDateTime.now());

        itemListaDesejosRepository.save(itemListaDesejos);
    }

    /**
     * Remove um jogo da lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     */
    @Transactional
    public void removerJogo(Long usuarioId, Long identificadorIGDB) {

        Jogo jogo = jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .orElseThrow(() -> new RuntimeException(
                        "Jogo não encontrado."));

        if (!itemListaDesejosRepository.existsByUsuarioIdAndJogoId(
                usuarioId, jogo.getId())) {

            throw new RuntimeException(
                    "Item da lista de desejos não encontrado.");

        }

        itemListaDesejosRepository.deleteByUsuarioIdAndJogoId(
                usuarioId, jogo.getId());
    }

    /**
     * Consulta os jogos da lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @return lista de resultados da consulta
     */
    @Transactional
    public List<ItemListaDesejosDTO> listarJogos(Long usuarioId) {

        if (usuarioRepository.findById(usuarioId).isEmpty()) {
            throw new RuntimeException("Usuário não encontrado.");
        }

        List<ItemListaDesejos> itens =
                itemListaDesejosRepository.findByUsuarioId(usuarioId);

        List<ItemListaDesejosDTO> itensDTO = new ArrayList<>();

        for (ItemListaDesejos item : itens) {
            itensDTO.add(converterParaDTO(item));
        }

        return itensDTO;
    }

    /**
     * Verifica se o jogo está na lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return verdadeiro se o jogo estiver na lista
     */
    @Transactional
    public boolean verificarJogoNaLista(
            Long usuarioId, Long identificadorIGDB) {

        Optional<Jogo> jogoOptional =
                jogoRepository.findByIdentificadorIGDB(identificadorIGDB);

        if (jogoOptional.isEmpty()) {
            return false;
        }

        return itemListaDesejosRepository.existsByUsuarioIdAndJogoId(
                usuarioId, jogoOptional.get().getId());
    }
}
