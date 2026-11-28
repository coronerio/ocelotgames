
package br.edu.unoesc.springboot.ocelotGames.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioAtualizacaoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;

/**
 * Gerencia o cadastro, a consulta, a atualização e a desativação de usuários.
 */
@Service
public class UsuarioService {

    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(
            PasswordEncoder passwordEncoder,
            UsuarioRepository usuarioRepository) {

        this.passwordEncoder = passwordEncoder;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Valida os dados de cadastro e persiste o usuário com a senha codificada.
     *
     * @param dados dados enviados pelo usuário
     * @return resultado da operação
     */
    @Transactional
    public UsuarioDTO cadastrar(UsuarioCadastroDTO dados) {

        if (dados == null) {
            throw new IllegalArgumentException(
                    "Dados de cadastro não informados.");
        }

        String nome = validarNome(dados.getNome());
        String senha = validarSenha(dados.getSenha());

        if (usuarioRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException(
                    "Nome de usuário já cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setSenha(passwordEncoder.encode(senha));

        usuarioRepository.saveAndFlush(usuario);

        return converterParaDTO(usuario);
    }

    /**
     * Consulta um registro pelo identificador informado.
     *
     * @param id identificador do registro
     * @return resultado da operação
     */
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Usuário não encontrado."));

        return converterParaDTO(usuario);
    }

    /**
     * Consulta o usuário pelo nome, sem distinguir maiúsculas de minúsculas.
     *
     * @param nome nome utilizado na consulta
     * @return resultado da operação
     */
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorNome(String nome) {

        String nomeValidado = validarNome(nome);

        Usuario usuario = usuarioRepository
                .findByNomeIgnoreCase(nomeValidado)
                .orElseThrow(() -> new RuntimeException(
                        "Usuário não encontrado."));

        return converterParaDTO(usuario);
    }

    /**
     * Atualiza o nome do usuário após validar sua disponibilidade.
     *
     * @param id identificador do registro
     * @param dados dados enviados pelo usuário
     * @return resultado da operação
     */
    @Transactional
    public UsuarioDTO alterarUsuario(
            Long id,
            UsuarioAtualizacaoDTO dados) {

        if (dados == null) {
            throw new IllegalArgumentException(
                    "Dados de atualização não informados.");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Usuário não encontrado."));

        String novoNome = validarNome(dados.getNome());

        usuarioRepository.findByNomeIgnoreCase(novoNome)
                .ifPresent(outroUsuario -> {

                    if (!outroUsuario.getId().equals(usuario.getId())) {
                        throw new IllegalArgumentException(
                                "Nome de usuário já cadastrado.");
                    }
                });

        usuario.setNome(novoNome);

        usuarioRepository.save(usuario);

        return converterParaDTO(usuario);
    }

    /**
     * Desativa a conta sem excluir fisicamente o registro.
     *
     * @param id identificador do registro
     */
    @Transactional
    public void desativarUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Usuário não encontrado."));

        usuario.setAtivo(false);

        usuarioRepository.save(usuario);
    }

    private String validarNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome de usuário não pode ser vazio.");
        }

        return nome.trim();
    }

    private String validarSenha(String senha) {

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                    "A senha não pode ser vazia.");
        }

        if (senha.length() < 6) {
            throw new IllegalArgumentException(
                    "A senha deve ter no mínimo 6 caracteres.");
        }

        return senha;
    }

    private UsuarioDTO converterParaDTO(Usuario usuario) {

        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getDataCadastro()
        );
    }
}
