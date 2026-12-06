package br.com.avesderapina.guilda.integration;

import br.com.avesderapina.guilda.dto.auth.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthEContaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fluxoCompletoCadastroLoginLogoutAlterarSenhaEExcluirConta() throws Exception {
        // US001 - Cadastro de Solicitante
        var cadSol = new CadastroSolicitanteRequest(
                "Simone Leite", "simone.auth@email.com", "Vale da Sirigueira", "Senha@123", "Senha@123");
        mockMvc.perform(post("/auth/cadastro/solicitante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cadSol)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Cadastro realizado com sucesso!"));

        // US002 - E-mail duplicado globalmente entre Solicitante e Aventureiro
        var cadAdvDup = new CadastroAventureiroRequest(
                "Sebastião Borges", "simone.auth@email.com", "Mago", "Senha@123", "Senha@123");
        mockMvc.perform(post("/auth/cadastro/aventureiro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cadAdvDup)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Este e-mail já está em uso por outro usuário."));

        // US002 - Cadastro de Aventureiro com criação automática de grupo solo e métricas zeradas
        var cadAdv = new CadastroAventureiroRequest(
                "Sebastião Borges", "tiao.auth@email.com", "Mago", "Senha@123", "Senha@123");
        mockMvc.perform(post("/auth/cadastro/aventureiro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cadAdv)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Cadastro realizado com sucesso! Bem-vindo à guilda."));

        // US004 - Login com senha errada deve retornar mensagem genérica
        var loginErrado = new LoginRequest("tiao.auth@email.com", "Errada@999");
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginErrado)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-mail ou senha incorretos."));

        // US004 - Login válido
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("tiao.auth@email.com", "Senha@123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = loginJson.get("token").asText();
        long advId = loginJson.get("usuarioId").asLong();

        // Verifica perfil criado com grupo solo e métricas = 0
        mockMvc.perform(get("/aventureiros/{id}", advId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missoesAceitas").value(0))
                .andExpect(jsonPath("$.missoesBemSucedidas").value(0))
                .andExpect(jsonPath("$.descricao").value("Este herói é de poucas palavras"))
                .andExpect(jsonPath("$.grupos.length()").value(1))
                .andExpect(jsonPath("$.grupos[0].ehGrupoSolo").value(true));

        // RNF008 - Upload e leitura de foto de perfil
        MockMultipartFile foto = new MockMultipartFile(
                "arquivo", "avatar.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3, 4});
        mockMvc.perform(multipart("/usuarios/me/foto")
                        .file(foto)
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        })
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/usuarios/{id}/foto", advId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        // US013 - Solicitação neutra de recuperação de senha
        mockMvc.perform(post("/auth/recuperar-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RecuperarSenhaRequest("naoexiste@email.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Se o e-mail estiver cadastrado, enviaremos instruções para redefinição de senha."));

        // US012 - Alterar senha com senha atual errada
        mockMvc.perform(put("/usuarios/me/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlterarSenhaRequest("Errada@123", "NovaSenha@123", "NovaSenha@123"))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("A senha atual informada está incorreta."));

        // US012 - Alterar senha com sucesso (invalida token anterior)
        mockMvc.perform(put("/usuarios/me/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlterarSenhaRequest("Senha@123", "NovaSenha@123", "NovaSenha@123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sua senha foi alterada com segurança"));

        // Novo login com a nova senha
        MvcResult reloginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("tiao.auth@email.com", "NovaSenha@123"))))
                .andExpect(status().isOk())
                .andReturn();
        String novoToken = objectMapper.readTree(reloginResult.getResponse().getContentAsString()).get("token").asText();

        // US005 - Logout invalida token
        mockMvc.perform(post("/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + novoToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/aventureiros/me/painel")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + novoToken))
                .andExpect(status().isUnauthorized());

        // Novo login para US014 - Exclusão de conta
        MvcResult reLogin2 = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("tiao.auth@email.com", "NovaSenha@123"))))
                .andExpect(status().isOk())
                .andReturn();
        String tokenExclusao = objectMapper.readTree(reLogin2.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(delete("/usuarios/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenExclusao)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ExcluirContaRequest("NovaSenha@123"))))
                .andExpect(status().isOk());

        // US008 Cenário 3 - Conta excluída retorna 404
        MvcResult getExcluido = mockMvc.perform(get("/aventureiros/{id}", advId))
                .andExpect(status().isNotFound())
                .andReturn();
        assertThat(getExcluido.getResponse().getStatus()).isEqualTo(404);
    }
}
