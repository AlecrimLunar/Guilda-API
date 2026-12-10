package br.com.avesderapina.guilda.config;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.missao.Missao;
import br.com.avesderapina.guilda.domain.missao.OfertaMissao;
import br.com.avesderapina.guilda.domain.missao.SugestaoMissao;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import br.com.avesderapina.guilda.repository.*;
import br.com.avesderapina.guilda.service.NotificacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final AventureiroRepository aventureiroRepository;
    private final GrupoRepository grupoRepository;
    private final ConviteGrupoRepository conviteGrupoRepository;
    private final MissaoRepository missaoRepository;
    private final SugestaoMissaoRepository sugestaoMissaoRepository;
    private final OfertaMissaoRepository ofertaMissaoRepository;
    private final NotificacaoService notificacaoService;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(
            UsuarioRepository usuarioRepository,
            SolicitanteRepository solicitanteRepository,
            AventureiroRepository aventureiroRepository,
            GrupoRepository grupoRepository,
            ConviteGrupoRepository conviteGrupoRepository,
            MissaoRepository missaoRepository,
            SugestaoMissaoRepository sugestaoMissaoRepository,
            OfertaMissaoRepository ofertaMissaoRepository,
            NotificacaoService notificacaoService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.aventureiroRepository = aventureiroRepository;
        this.grupoRepository = grupoRepository;
        this.conviteGrupoRepository = conviteGrupoRepository;
        this.missaoRepository = missaoRepository;
        this.sugestaoMissaoRepository = sugestaoMissaoRepository;
        this.ofertaMissaoRepository = ofertaMissaoRepository;
        this.notificacaoService = notificacaoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        String senhaPadraoHash = passwordEncoder.encode("Senha@123");

        // Solicitantes
        Solicitante simone = criarSolicitante("Simone Leite", "simoneagro@email.com", "Vale da Sirigueira", senhaPadraoHash);
        Solicitante aldric = criarSolicitante("Barão Aldric de Corvo Negro", "aldric@email.com", "Fortaleza de Corvo Negro", senhaPadraoHash);
        Solicitante borin = criarSolicitante("Taverneiro Borin", "borin@email.com", "Porto Dourado", senhaPadraoHash);

        // Aventureiros + grupos solo
        Aventureiro sebastiao = criarAventureiro(
                "Sebastião Borges", "TiaoMagias@email.com", "Mago",
                "Mestre das artes arcanas e conjurações antigas da Torre de Pedra.", 8, 6, senhaPadraoHash);
        Aventureiro lyra = criarAventureiro(
                "Lyra Sombravento", "lyra@email.com", "Ladino",
                "Batedora silenciosa especialista em infiltração, furtividade e desarme de armadilhas.", 6, 5, senhaPadraoHash);
        Aventureiro gawain = criarAventureiro(
                "Sir Gawain de Ferro", "gawain@email.com", "Guerreiro",
                "Cavaleiro juramentado da Ordem do Escudo Solar. Nunca recua diante de um cerco.", 9, 7, senhaPadraoHash);
        Aventureiro isolde = criarAventureiro(
                "Irmã Isolde", "isolde@email.com", "Clérigo",
                "Curandeira devota da Chama Dourada e guardiã de relíquias sagradas.", 5, 4, senhaPadraoHash);
        Aventureiro kaelen = criarAventureiro(
                "Kaelen Vento-Cortante", "kaelen@email.com", "Arqueiro",
                null, 2, 1, senhaPadraoHash);

        criarGrupoSolo(sebastiao);
        criarGrupoSolo(lyra);
        criarGrupoSolo(gawain);
        criarGrupoSolo(isolde);
        criarGrupoSolo(kaelen);

        // Grupos multiusuário
        GrupoAventureiros avesNoturnas = criarGrupo("Aves Noturnas",
                "Companhia veterana especializada em escoltas noturnas, caça a monstros e mistérios arcanos.",
                sebastiao, List.of(sebastiao, lyra, isolde), 5, 4);

        GrupoAventureiros escudoSolar = criarGrupo("Escudo Solar",
                "Ordem marcial dedicada à defesa de fortalezas, fronteiras e caravanas reais.",
                gawain, List.of(gawain, isolde, kaelen), 4, 3);

        GrupoAventureiros laminasCrepusculo = criarGrupo("Lâminas do Crepúsculo",
                "Bando ágil para reconhecimento, resgates e contratos discretos.",
                lyra, List.of(lyra, kaelen), 2, 1);

        // Convite pendente
        ConviteGrupo conviteKaelen = new ConviteGrupo();
        conviteKaelen.setGrupo(avesNoturnas);
        conviteKaelen.setAventureiroConvidado(kaelen);
        conviteGrupoRepository.save(conviteKaelen);

        // Missões
        Missao m1 = criarMissao(
                "Escolta da Caravana de Especiarias",
                "Proteger três carroças de especiarias raras pela Estrada Antiga contra salteadores e lobos atrozes.",
                "Vale da Sirigueira",
                simone,
                List.of("15 moedas de ouro", "Baú de ervas medicinais"),
                false, false, null);
        m1.getGruposQueAceitaram().add(avesNoturnas);
        m1.getGruposQueAceitaram().add(escudoSolar);
        missaoRepository.save(m1);

        Missao m2 = criarMissao(
                "Expurgar Ninho de Gárgulas",
                "Eliminar as gárgulas de pedra que tomaram a torre norte e ameaçam a guarnição noturna.",
                "Fortaleza de Corvo Negro",
                aldric,
                List.of("40 moedas de ouro", "Brasão de Honra do Bastião"),
                false, false, null);

        Missao m3 = criarMissao(
                "Recuperar o Cálice da Aurora",
                "Investigar o naufrágio da galé mercante na Enseada Bruma e recuperar o cálice cerimonial.",
                "Porto Dourado",
                borin,
                List.of("25 moedas de ouro", "Hospedagem vitalícia na Taverna do Porto"),
                false, false, null);

        Missao m4 = criarMissao(
                "Praga nos Celeiros do Sul",
                "Exterminar os ratos gigantes que contaminaram os estoques de grãos antes do inverno.",
                "Vale da Sirigueira",
                simone,
                List.of("8 moedas de ouro"),
                true, true, avesNoturnas);
        m4.getGruposQueAceitaram().add(avesNoturnas);
        m4.getGruposQueAceitaram().add(laminasCrepusculo);
        missaoRepository.save(m4);

        Missao m5 = criarMissao(
                "Patrulha das Ruínas Nebulosas",
                "Limpar a antiga estrada de pedra entre o pântano e a cidadela de espectros errantes.",
                "Pântano Cinzento",
                aldric,
                List.of("30 moedas de ouro", "Espada rúnica"),
                true, true, escudoSolar);
        m5.getGruposQueAceitaram().add(escudoSolar);
        missaoRepository.save(m5);

        criarMissao(
                "Busca pelo Mensageiro Desaparecido",
                "Rastrear o emissário real que partiu na tempestade rumo ao passo montanhoso.",
                "Estrada Real",
                borin,
                List.of(),
                true, false, null);

        // Sugestão e Oferta Direta
        SugestaoMissao sugestao = new SugestaoMissao();
        sugestao.setMissao(m2);
        sugestao.setGrupo(avesNoturnas);
        sugestao.setAventureiro(lyra);
        sugestao.setObservacao("A recompensa do Barão é alta e nossas magias podem derrubar as gárgulas.");
        sugestaoMissaoRepository.save(sugestao);

        OfertaMissao oferta = new OfertaMissao();
        oferta.setMissao(m2);
        oferta.setGrupo(escudoSolar);
        oferta.setSolicitante(aldric);
        ofertaMissaoRepository.save(oferta);

        // Notificações
        notificacaoService.notificar(kaelen, TipoNotificacao.CONVITE_GRUPO_RECEBIDO,
                "Sebastião Borges convidou você para o grupo \"Aves Noturnas\".", "/painel/aventureiro");
        notificacaoService.notificar(sebastiao, TipoNotificacao.MISSAO_SUGERIDA,
                "Lyra Sombravento sugeriu a missão \"Expurgar Ninho de Gárgulas\" para o grupo \"Aves Noturnas\".",
                "/missoes/" + m2.getId());
        notificacaoService.notificar(gawain, TipoNotificacao.OFERTA_MISSAO_RECEBIDA,
                "Barão Aldric de Corvo Negro ofertou a missão \"Expurgar Ninho de Gárgulas\" para o grupo \"Escudo Solar\".",
                "/missoes/" + m2.getId());

        log.info("Dados de mock (perfil dev) carregados com sucesso. Senha padrão das contas de teste: Senha@123");
    }

    private Solicitante criarSolicitante(String nome, String email, String cidade, String senhaHash) {
        Solicitante s = new Solicitante();
        s.setNome(nome);
        s.setEmail(email.toLowerCase());
        s.setCidade(cidade);
        s.setSenhaHash(senhaHash);
        return solicitanteRepository.save(s);
    }

    private Aventureiro criarAventureiro(
            String nome,
            String email,
            String classe,
            String descricao,
            int aceitas,
            int bemSucedidas,
            String senhaHash
    ) {
        Aventureiro a = new Aventureiro();
        a.setNome(nome);
        a.setEmail(email.toLowerCase());
        a.setClasse(classe);
        a.setDescricao(descricao);
        a.setMissoesAceitas(aceitas);
        a.setMissoesBemSucedidas(bemSucedidas);
        a.setSenhaHash(senhaHash);
        return aventureiroRepository.save(a);
    }

    private void criarGrupoSolo(Aventureiro chefe) {
        GrupoAventureiros solo = new GrupoAventureiros();
        solo.setNome("Grupo Solo - " + chefe.getNome());
        solo.setDescricao("Grupo solo padrão de " + chefe.getNome());
        solo.setEhGrupoSolo(true);
        solo.setChefe(chefe);
        solo.adicionarMembro(chefe);
        grupoRepository.save(solo);
    }

    private GrupoAventureiros criarGrupo(
            String nome,
            String descricao,
            Aventureiro chefe,
            List<Aventureiro> membros,
            int aceitas,
            int bemSucedidas
    ) {
        GrupoAventureiros grupo = new GrupoAventureiros();
        grupo.setNome(nome);
        grupo.setDescricao(descricao);
        grupo.setEhGrupoSolo(false);
        grupo.setChefe(chefe);
        grupo.setMissoesAceitas(aceitas);
        grupo.setMissoesBemSucedidas(bemSucedidas);
        for (Aventureiro m : membros) {
            grupo.adicionarMembro(m);
        }
        return grupoRepository.save(grupo);
    }

    private Missao criarMissao(
            String nome,
            String objetivo,
            String local,
            Solicitante solicitante,
            List<String> recompensas,
            boolean foiRealizada,
            boolean realizadaComSucesso,
            GrupoAventureiros vencedor
    ) {
        Missao m = new Missao();
        m.setNome(nome);
        m.setObjetivo(objetivo);
        m.setLocal(local);
        m.setSolicitante(solicitante);
        m.definirRecompensas(recompensas);
        m.setFoiRealizada(foiRealizada);
        m.setRealizadaComSucesso(realizadaComSucesso);
        m.setGrupoQueConcluiu(vencedor);
        return missaoRepository.save(m);
    }
}
