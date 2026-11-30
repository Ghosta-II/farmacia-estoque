package br.edu.farmacia.service;

import br.edu.farmacia.dto.AlertasResponse;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.dto.ProdutoSaldoResponse;
import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.Produto;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AlertaService {

  private final LoteRepository lotes;
  private final ProdutoRepository produtos;
  private final int diasDeAviso;

  public AlertaService(
      LoteRepository lotes,
      ProdutoRepository produtos,
      @Value("${farmacia.alertas.dias-de-aviso}") int diasDeAviso) {
    this.lotes = lotes;
    this.produtos = produtos;
    this.diasDeAviso = diasDeAviso;
  }

  public AlertasResponse consultar() {
    return consultarEm(LocalDate.now());
  }

  // Recebe o dia por parâmetro para o teste poder escolher a data.
  AlertasResponse consultarEm(LocalDate hoje) {
    LocalDate limiteDoAviso = hoje.plusDays(diasDeAviso);
    List<LoteResponse> vencidos = new ArrayList<>();
    List<LoteResponse> aVencer = new ArrayList<>();
    Map<Long, Integer> saldoPorProduto = new HashMap<>();

    // Uma passada pelos lotes ativos: soma o saldo de cada produto e separa os alertas de validade.
    for (Lote lote : lotes.findAllByOrderByDataValidadeAsc()) {
      if (lote.isAtivo()) {
        Long produtoId = lote.getProduto().getId();
        int saldoAteAqui = saldoPorProduto.getOrDefault(produtoId, 0);
        saldoPorProduto.put(produtoId, saldoAteAqui + lote.getQuantidadeAtual());

        if (lote.getQuantidadeAtual() > 0) {
          if (lote.estaVencido(hoje)) {
            vencidos.add(LoteResponse.de(lote));
          } else if (!lote.getDataValidade().isAfter(limiteDoAviso)) {
            aVencer.add(LoteResponse.de(lote));
          }
        }
      }
    }

    // Uma passada pelos produtos ativos: compara o saldo com o estoque mínimo.
    List<ProdutoSaldoResponse> esgotados = new ArrayList<>();
    List<ProdutoSaldoResponse> pertoDeEsgotar = new ArrayList<>();
    for (Produto produto : produtos.findByAtivoOrderByNomeAsc(true)) {
      int saldo = saldoPorProduto.getOrDefault(produto.getId(), 0);
      if (saldo == 0) {
        esgotados.add(ProdutoSaldoResponse.de(produto, saldo));
      } else if (saldo <= produto.getEstoqueMinimo()) {
        pertoDeEsgotar.add(ProdutoSaldoResponse.de(produto, saldo));
      }
    }

    return new AlertasResponse(vencidos, aVencer, esgotados, pertoDeEsgotar);
  }
}
