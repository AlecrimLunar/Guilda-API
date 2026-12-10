package br.com.avesderapina.guilda.integration;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.dto.auth.CadastroAventureiroRequest;
import br.com.avesderapina.guilda.dto.auth.LoginRequest;
import br.com.avesderapina.guilda.dto.grupo.CriarGrupoRequest;
import br.com.avesderapina.guilda.dto.grupo.TransferirChefiaRequest;
import br.com.avesderapina.guilda.repository.ConviteGrupoRepository;
import br.com.avesderapina.guilda.service.ConviteGrupoService;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilGrupoConviteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ConviteGrupoRepository conviteGrupoRepository;

    @Autowired
    private ConviteGrupoService conviteGrupoService;

    @Test
    void criacaoGrupoRecusaDissolucaoAutomaticaExpiracaoETransferenciaChefia() throws Exception {
        var adv1 = registrarELogarAventureiro("Lider Alfa", "alfa.grp@email.com", "Guerreiro");
        var adv2 = registrarELogarAventureiro("Mago Beta", "beta.grp@email.com", "Mago");

        // US006 Cenário 2 - Não pode criar grupo convidando apenas a si mesmo / vazio
        mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Sem Membros", "Teste", List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Você precisa convidar pelo menos um aventureiro para formar um novo grupo."));

        // US006 Cenário 1 - Criar grupo convidando adv2
        MvcResult grupoRes = mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Falcões Rubros", "Caçadores de recompensas", List.of(adv2.id())))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chefeId").value(adv1.id()))
                .andReturn();
        long grupoId = objectMapper.readTree(grupoRes.getResponse().getContentAsString()).get("id").asLong();

        // US007 Cenário 2 & 3 - adv2 recusa o único convite e o grupo é dissolvido automaticamente
        MvcResult convitesRes = mockMvc.perform(get("/convites/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv2.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn();
        long conviteId = objectMapper.readTree(convitesRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        mockMvc.perform(post("/convites/{id}/recusar", conviteId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv2.token()))
                .andExpect(status().isOk());

        // Grupo dissolvido retorna 404
        mockMvc.perform(get("/grupos/{id}", grupoId))
                .andExpect(status().isNotFound());

        // Chefe recebeu notificação de dissolução
        mockMvc.perform(get("/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].mensagem")
                        .value("Infelizmente, todos recusaram seu convite e o grupo foi desfeito."));

        // Novo grupo para testar expiração de 7 dias
        MvcResult grupoExpRes = mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Grupo Expirado", null, List.of(adv2.id())))))
                .andExpect(status().isCreated())
                .andReturn();
        long grupoExpId = objectMapper.readTree(grupoExpRes.getResponse().getContentAsString()).get("id").asLong();

        ConviteGrupo conviteParaExpirar = conviteGrupoRepository.findAll().stream()
                .filter(c -> c.getGrupo().getId().equals(grupoExpId))
                .findFirst()
                .orElseThrow();
        conviteParaExpirar.setExpiraEm(Instant.now().minus(1, ChronoUnit.DAYS));
        conviteGrupoRepository.save(conviteParaExpirar);

        conviteGrupoService.expirarConvitesVencidos(Instant.now());
        mockMvc.perform(get("/grupos/{id}", grupoExpId))
                .andExpect(status().isNotFound());

        // Novo grupo com aceite e transferência de chefia (US016)
        MvcResult grupoAtivoRes = mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Asas Douradas", "Equipe de elite", List.of(adv2.id())))))
                .andExpect(status().isCreated())
                .andReturn();
        long grupoAtivoId = objectMapper.readTree(grupoAtivoRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult convAtivoRes = mockMvc.perform(get("/convites/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv2.token()))
                .andExpect(status().isOk())
                .andReturn();
        long convAtivoId = objectMapper.readTree(convAtivoRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        mockMvc.perform(post("/convites/{id}/aceitar", convAtivoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv2.token()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/grupos/{id}/chefe", grupoAtivoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TransferirChefiaRequest(adv2.id()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chefeId").value(adv2.id()));

        // Busca de aventureiros por nome e por ID
        mockMvc.perform(get("/aventureiros").param("termo", "Mago Beta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(adv2.id()))
                .andExpect(jsonPath("$.content[0].classe").value("Mago"));

        mockMvc.perform(get("/aventureiros").param("termo", String.valueOf(adv1.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(adv1.id()));

        // Busca de grupo por ID numérico
        mockMvc.perform(get("/grupos").param("nome", String.valueOf(grupoAtivoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(grupoAtivoId));

        // Upload de foto do grupo (apenas novo Chefe adv2 pode, membro comum adv1 recebe 403)
        MockMultipartFile fotoGrupo = new MockMultipartFile(
                "arquivo", "brasao.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3, 4});
        mockMvc.perform(multipart("/grupos/{id}/foto", grupoAtivoId)
                        .file(fotoGrupo)
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        })
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv1.token()))
                .andExpect(status().isForbidden());

        mockMvc.perform(multipart("/grupos/{id}/foto", grupoAtivoId)
                        .file(fotoGrupo)
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        })
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adv2.token()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/grupos/{id}/foto", grupoAtivoId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    private UserCreds registrarELogarAventureiro(String nome, String email, String classe) throws Exception {
        mockMvc.perform(post("/auth/cadastro/aventureiro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CadastroAventureiroRequest(nome, email, classe, "Senha@123", "Senha@123"))))
                .andExpect(status().isCreated());

        MvcResult res = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "Senha@123"))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return new UserCreds(json.get("usuarioId").asLong(), json.get("token").asText());
    }

    private record UserCreds(long id, String token) {}
}
