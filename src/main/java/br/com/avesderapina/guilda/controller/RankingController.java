package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.ranking.RankingGrupoItemResponse;
import br.com.avesderapina.guilda.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ranking")
@Tag(name = "Ranking", description = "Ranking geral dos grupos da guilda")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/grupos")
    @Operation(summary = "Consultar Ranking Geral de Grupos (US031)")
    public ResponseEntity<Page<RankingGrupoItemResponse>> rankingGrupos(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(rankingService.listarRanking(pageable));
    }
}
