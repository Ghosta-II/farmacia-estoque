package br.edu.farmacia.domain;

import br.edu.farmacia.domain.exception.RegraNegocioException;
import java.time.LocalDate;

public enum TipoMovimentacao {
  ENTRADA {
    @Override
    void reverterNoLote(Lote lote, int quantidade, LocalDate dataReferencia) {
      lote.debitar(quantidade, dataReferencia);
    }
  },
  SAIDA {
    @Override
    void reverterNoLote(Lote lote, int quantidade, LocalDate dataReferencia) {
      lote.creditar(quantidade);
    }
  },
  ESTORNO {
    @Override
    void reverterNoLote(Lote lote, int quantidade, LocalDate dataReferencia) {
      throw new RegraNegocioException(
          "Não é possível estornar uma movimentação que já é um estorno.");
    }
  };

  abstract void reverterNoLote(Lote lote, int quantidade, LocalDate dataReferencia);
}
