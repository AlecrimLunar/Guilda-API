package br.com.avesderapina.guilda.scheduler;

import br.com.avesderapina.guilda.service.ConviteGrupoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ExpiracaoConvitesScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiracaoConvitesScheduler.class);

    private final ConviteGrupoService conviteGrupoService;

    public ExpiracaoConvitesScheduler(ConviteGrupoService conviteGrupoService) {
        this.conviteGrupoService = conviteGrupoService;
    }

    @Scheduled(fixedDelayString = "${guilda.convites.verificacao-ms:300000}")
    public void verificarConvitesExpirados() {
        int expirados = conviteGrupoService.expirarConvitesVencidos(Instant.now());
        if (expirados > 0) {
            log.info("Expirados automaticamente {} convites de grupo vencidos.", expirados);
        }
    }
}
