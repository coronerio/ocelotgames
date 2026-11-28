
package br.edu.unoesc.springboot.ocelotGames.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UsuarioRepository usuarioRepository) {

        return nome -> {

            Usuario usuario = usuarioRepository
                    .findByNomeIgnoreCase(nome)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "Usuário não encontrado."
                            )
                    );

            return User.withUsername(usuario.getNome())
                    .password(usuario.getSenha())
                    .disabled(!Boolean.TRUE.equals(usuario.getAtivo()))
                    .roles("USER")
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(autorizacao -> autorizacao
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/usuarios"
                ).permitAll()
                .anyRequest().permitAll()
            )

            .formLogin(formulario -> formulario
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler((requisicao, resposta, autenticacao) -> {
                    resposta.setStatus(HttpStatus.OK.value());
                    resposta.setContentType("application/json");
                    resposta.setCharacterEncoding("UTF-8");
                    resposta.getWriter().write(
                        "{\"mensagem\":\"Login realizado com sucesso.\"}"
                    );
                })
                .failureHandler((requisicao, resposta, excecao) -> {
                    resposta.setStatus(HttpStatus.UNAUTHORIZED.value());
                    resposta.setContentType("application/json");
                    resposta.setCharacterEncoding("UTF-8");
                    resposta.getWriter().write(
                        "{\"mensagem\":\"Usuário ou senha inválidos.\"}"
                    );
                })
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessHandler((requisicao, resposta, autenticacao) -> {
                    resposta.setStatus(HttpStatus.OK.value());
                    resposta.setContentType("application/json");
                    resposta.setCharacterEncoding("UTF-8");
                    resposta.getWriter().write(
                        "{\"mensagem\":\"Sessão encerrada com sucesso.\"}"
                    );
                })
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .httpBasic(basico -> basico.disable());

        return http.build();
    }
}
