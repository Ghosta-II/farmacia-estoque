package br.edu.farmacia.dto;

import java.util.List;

// Os quatro alertas do painel: dois olham a validade dos lotes, dois olham o saldo dos produtos.
public record AlertasResponse(
    List<LoteResponse> lotesVencidos,
    List<LoteResponse> lotesAVencer,
    List<ProdutoSaldoResponse> produtosEsgotados,
    List<ProdutoSaldoResponse> produtosPertoDeEsgotar) {}
