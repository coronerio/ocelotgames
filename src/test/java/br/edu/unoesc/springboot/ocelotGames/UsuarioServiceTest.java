
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioAtualizacaoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Felipe");
        usuario.setSenha("senhaCriptografada");
        usuario.setAtivo(true);
    }

    // CADASTRAR

    @Test
    void deveCadastrarUsuario() {

        UsuarioCadastroDTO dados = new UsuarioCadastroDTO(
                "Felipe",
                "senha123"
        );

        when(usuarioRepository.existsByNomeIgnoreCase("Felipe"))
                .thenReturn(false);

        when(passwordEncoder.encode("senha123"))
                .thenReturn("senhaCriptografada");

        when(usuarioRepository.saveAndFlush(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioDTO resultado = usuarioService.cadastrar(dados);

        assertNotNull(resultado);
        assertEquals("Felipe", resultado.getNome());

        verify(passwordEncoder).encode("senha123");
        verify(usuarioRepository).saveAndFlush(any(Usuario.class));
    }

    @Test
    void naoDeveCadastrarUsuarioComNomeDuplicado() {

        UsuarioCadastroDTO dados = new UsuarioCadastroDTO(
                "Felipe",
                "senha123"
        );

        when(usuarioRepository.existsByNomeIgnoreCase("Felipe"))
                .thenReturn(true);

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> usuarioService.cadastrar(dados)
        );

        assertEquals(
                "Nome de usuário já cadastrado.",
                excecao.getMessage()
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    // BUSCAR POR ID

    @Test
    void deveBuscarUsuarioPorId() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        UsuarioDTO resultado = usuarioService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("Felipe", resultado.getNome());
        assertEquals(1L, resultado.getId());
    }

    @Test
    void naoDeveBuscarUsuarioInexistentePorId() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorId(1L)
        );

        assertEquals(
                "Usuário não encontrado.",
                excecao.getMessage()
        );
    }

    // BUSCAR POR NOME

    @Test
    void deveBuscarUsuarioPorNome() {

        when(usuarioRepository.findByNomeIgnoreCase("Felipe"))
                .thenReturn(Optional.of(usuario));

        UsuarioDTO resultado =
                usuarioService.buscarPorNome("Felipe");

        assertNotNull(resultado);
        assertEquals("Felipe", resultado.getNome());
        assertEquals(1L, resultado.getId());
    }

    @Test
    void naoDeveBuscarUsuarioInexistentePorNome() {

        when(usuarioRepository.findByNomeIgnoreCase("Inexistente"))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> usuarioService.buscarPorNome("Inexistente")
        );

        assertEquals(
                "Usuário não encontrado.",
                excecao.getMessage()
        );
    }

    // ALTERAR USUARIO

    @Test
    void deveAlterarDadosDoUsuario() {

        UsuarioAtualizacaoDTO dados =
                new UsuarioAtualizacaoDTO("Felipe Atualizado");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository
                .findByNomeIgnoreCase("Felipe Atualizado"))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioDTO resultado =
                usuarioService.alterarUsuario(1L, dados);

        assertEquals(
                "Felipe Atualizado",
                resultado.getNome()
        );

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void devePermitirManterOProprioNomeNaAtualizacao() {

        UsuarioAtualizacaoDTO dados =
                new UsuarioAtualizacaoDTO("Felipe");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByNomeIgnoreCase("Felipe"))
                .thenReturn(Optional.of(usuario));

        UsuarioDTO resultado =
                usuarioService.alterarUsuario(1L, dados);

        assertEquals("Felipe", resultado.getNome());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void naoDeveAlterarParaNomeJaCadastrado() {

        UsuarioAtualizacaoDTO dados =
                new UsuarioAtualizacaoDTO("Outro Usuario");

        Usuario outroUsuario = new Usuario();
        outroUsuario.setId(2L);
        outroUsuario.setNome("Outro Usuario");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository
                .findByNomeIgnoreCase("Outro Usuario"))
                .thenReturn(Optional.of(outroUsuario));

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> usuarioService.alterarUsuario(1L, dados)
        );

        assertEquals(
                "Nome de usuário já cadastrado.",
                excecao.getMessage()
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void naoDeveAlterarUsuarioInexistente() {

        UsuarioAtualizacaoDTO dados =
                new UsuarioAtualizacaoDTO("Felipe Atualizado");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> usuarioService.alterarUsuario(1L, dados)
        );

        assertEquals(
                "Usuário não encontrado.",
                excecao.getMessage()
        );

        verify(usuarioRepository, never()).save(any());
    }

    // DESATIVAR USUARIO

    @Test
    void deveDesativarUsuario() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        usuarioService.desativarUsuario(1L);

        assertFalse(usuario.getAtivo());

        verify(usuarioRepository).save(usuario);
    }
}
