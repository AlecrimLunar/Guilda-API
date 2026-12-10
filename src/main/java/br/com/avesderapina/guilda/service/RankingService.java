package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.dto.ranking.RankingGrupoItemResponse;
import br.com.avesderapina.guilda.repository.GrupoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RankingService {

    private final GrupoRepository grupoRepository;

    public RankingService(GrupoRepository grupoRepository) {
        this.grupoRepository = grupoRepository;
    }

    @Transactional(readOnly = true)
    public Page<RankingGrupoItemResponse> listarRanking(Pageable pageable) {
        Page<GrupoAventureiros> page = grupoRepository.findRankingGeral(pageable);
        int basePosicao = page.getNumber() * page.getSize() + 1;
        List<RankingGrupoItemResponse> itens = new ArrayList<>();

        List<GrupoAventureiros> content = page.getContent();
        for (int i = 0; i < content.size(); i++) {
            GrupoAventureiros g = content.get(i);
            double taxa = Math.round(g.calcularTaxaSucesso() * 10000.0) / 100.0;
            itens.add(new RankingGrupoItemResponse(
                    basePosicao + i,
                    g.getId(),
                    g.getNome(),
                    g.getFotoPerfilPath() != null ? "/grupos/" + g.getId() + "/foto" : null,
                    g.isEhGrupoSolo(),
                    g.getChefe().getId(),
                    g.getChefe().getNome(),
                    g.getMembros().size(),
                    g.getMissoesAceitas(),
                    g.getMissoesBemSucedidas(),
                    taxa
            ));
        }

        return new PageImpl<>(itens, pageable, page.getTotalElements());
    }
}
