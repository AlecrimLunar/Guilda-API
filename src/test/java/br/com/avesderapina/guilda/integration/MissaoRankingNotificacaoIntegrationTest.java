package br.com.avesderapina.guilda.integration;

import br.com.avesderapina.guilda.dto.auth.CadastroAventureiroRequest;
import br.com.avesderapina.guilda.dto.auth.CadastroSolicitanteRequest;
import br.com.avesderapina.guilda.dto.auth.LoginRequest;
import br.com.avesderapina.guilda.dto.grupo.CriarGrupoRequest;
import br.com.avesderapina.guilda.dto.missao.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MissaoRankingNotificacaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void cicloCompletoMissaoConcorrenciaSugestaoConclusaoRankingEOpenApi() throws Exception {
        // Cria Solicitante e dois Aventureiros
        var sol = cadastrarELogarSolicitante("Simone Agro", "simone.missao@email.com", "Vale da Sirigueira");
        var chefe = cadastrarELogarAventureiro("Tião Magias", "tiao.missao@email.com", "Mago");
        var membro = cadastrarELogarAventureiro("Lira", "lira.missao@email.com", "Ladino");

        // Cria grupo entre chefe e membro, e membro aceita convite
        MvcResult grupoRes = mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + chefe.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Aves Noturnas", "Grupo de exploração", List.of(membro.id())))))
                .andExpect(status().isCreated())
                .andReturn();
        long grupoId = objectMapper.readTree(grupoRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult convRes = mockMvc.perform(get("/convites/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + membro.token()))
                .andExpect(status().isOk())
                .andReturn();
        long convId = objectMapper.readTree(convRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        mockMvc.perform(post("/convites/{id}/aceitar", convId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + membro.token()))
                .andExpect(status().isOk());

        // US019 - Solicitante cria missão com 2 recompensas
        MvcResult missaoRes = mockMvc.perform(post("/missoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CriarMissaoRequest(
                                "Escolta de Caravana",
                                "Proteger suprimentos até a vila vizinha",
                                "Vale da Sirigueira",
                                List.of("10 moedas de ouro", "Poção de cura")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recompensas.length()").value(2))
                .andExpect(jsonPath("$.status").value("Ativa"))
                .andReturn();
        long missaoId = objectMapper.readTree(missaoRes.getResponse().getContentAsString()).get("id").asLong();

        // US024 - Membro comum NÃO pode aceitar missão pelo grupo (403)
        mockMvc.perform(post("/missoes/{id}/aceitar", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + membro.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AceitarMissaoRequest(grupoId))))
                .andExpect(status().isForbidden());

        // US025 - Membro comum sugere missão ao Chefe
        mockMvc.perform(post("/missoes/{id}/sugestoes", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + membro.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SugerirMissaoRequest(grupoId, "Boa recompensa!"))))
                .andExpect(status().isCreated());

        // Chefe visualiza comentário da sugestão nos detalhes da missão; visitante não vê
        mockMvc.perform(get("/missoes/{id}", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + chefe.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sugestoesRecebidas.length()").value(1))
                .andExpect(jsonPath("$.sugestoesRecebidas[0].observacao").value("Boa recompensa!"));

        mockMvc.perform(get("/missoes/{id}", missaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sugestoesRecebidas.length()").value(0));

        // US024 / US034 - Chefe aceita missão pelo grupo e membro aceita pelo seu grupo solo (concorrência)
        mockMvc.perform(post("/missoes/{id}/aceitar", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + chefe.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AceitarMissaoRequest(grupoId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Em andamento"));

        mockMvc.perform(post("/missoes/{id}/aceitar", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + membro.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gruposQueAceitaram.length()").value(2));

        // US029 - Busca avançada com filtros
        mockMvc.perform(get("/missoes")
                        .param("termo", "Caravana")
                        .param("local", "Sirigueira")
                        .param("status", "EM_ANDAMENTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1));

        // US022 & US026 - Oferta direta para outro grupo e aceite pelo chefe
        var outroChefe = cadastrarELogarAventureiro("Kael", "kael.oferta@email.com", "Clérigo");
        var outroMembro = cadastrarELogarAventureiro("Bram", "bram.oferta@email.com", "Guerreiro");
        MvcResult grupoOfertaRes = mockMvc.perform(post("/grupos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + outroChefe.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CriarGrupoRequest("Escudo Solar", "Defensores", List.of(outroMembro.id())))))
                .andExpect(status().isCreated())
                .andReturn();
        long grupoOfertaId = objectMapper.readTree(grupoOfertaRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/missoes/{id}/ofertas", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new OfertarMissaoRequest(List.of(grupoOfertaId)))))
                .andExpect(status().isCreated());

        // Oferta duplicada bloqueada (409)
        mockMvc.perform(post("/missoes/{id}/ofertas", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new OfertarMissaoRequest(List.of(grupoOfertaId)))))
                .andExpect(status().isConflict());

        MvcResult painelOutroRes = mockMvc.perform(get("/aventureiros/me/painel")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + outroChefe.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ofertasRecebidasComoChefe.length()").value(1))
                .andReturn();
        long ofertaId = objectMapper.readTree(painelOutroRes.getResponse().getContentAsString())
                .get("ofertasRecebidasComoChefe").get(0).get("id").asLong();

        mockMvc.perform(post("/ofertas/{id}/aceitar", ofertaId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + outroChefe.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gruposQueAceitaram.length()").value(3));

        // US023 - Solicitante conclui missão escolhendo o grupo vencedor
        mockMvc.perform(patch("/missoes/{id}/concluir", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConcluirMissaoRequest(true, grupoId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.foiRealizada").value(true))
                .andExpect(jsonPath("$.realizadaComSucesso").value(true))
                .andExpect(jsonPath("$.grupoQueConcluiuId").value(grupoId));

        // US021 - Missão concluída não pode ser editada
        mockMvc.perform(put("/missoes/{id}", missaoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sol.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AtualizarMissaoRequest(
                                "Novo Nome", "Novo Obj", "Local", List.of()))))
                .andExpect(status().isUnprocessableEntity());

        // Métricas atualizadas no Aventureiro e no Ranking (US031)
        mockMvc.perform(get("/aventureiros/{id}", chefe.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missoesAceitas").value(1))
                .andExpect(jsonPath("$.missoesBemSucedidas").value(1));

        mockMvc.perform(get("/ranking/grupos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].grupoId").value(grupoId))
                .andExpect(jsonPath("$.content[0].missoesBemSucedidas").value(1));

        // US032 - Marcar notificações como lidas
        mockMvc.perform(patch("/notificacoes/ler-todas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + chefe.token()))
                .andExpect(status().isOk());

        // US033 - OpenAPI acessível
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }

    private UserCreds cadastrarELogarSolicitante(String nome, String email, String cidade) throws Exception {
        mockMvc.perform(post("/auth/cadastro/solicitante")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CadastroSolicitanteRequest(nome, email, cidade, "Senha@123", "Senha@123"))))
                .andExpect(status().isCreated());

        MvcResult res = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "Senha@123"))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return new UserCreds(json.get("usuarioId").asLong(), json.get("token").asText());
    }

    private UserCreds cadastrarELogarAventureiro(String nome, String email, String classe) throws Exception {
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
