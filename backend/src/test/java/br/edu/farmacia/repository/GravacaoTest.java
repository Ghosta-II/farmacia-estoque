package br.edu.farmacia.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.entity.Categoria;
import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.Perfil;
import br.edu.farmacia.entity.Produto;
import br.edu.farmacia.entity.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class GravacaoTest {

  private static final LocalDate VALIDADE = LocalDate.of(2027, 12, 31);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 28, 19, 0);

  @Autowired private UsuarioRepository usuarios;
  @Autowired private ProdutoRepository produtos;
  @Autowired private LoteRepository lotes;
  @PersistenceContext private EntityManager entityManager;

  @Test
  void usuarioGravadoVoltaDoBancoComIdEData() {
    Usuario gravado =
        usuarios.save(
            Usuario.novo("Amanda Nunes", "teste.amanda", "hash123", Perfil.FARMACEUTICO_RT));
    esvaziarMemoria();

    Usuario lido = usuarios.findById(gravado.getId()).orElseThrow();

    assertNotNull(lido.getId());
    assertNotNull(lido.getCriadoEm());
    assertEquals("Amanda Nunes", lido.getNomeCompleto());
    assertEquals("teste.amanda", lido.getLogin());
    assertEquals(Perfil.FARMACEUTICO_RT, lido.getPerfil());
    assertTrue(lido.podeEntrar());
  }

  @Test
  void produtoGravadoVoltaDoBancoComIdEDatas() {
    Produto gravado =
        produtos.save(
            Produto.novo("T-INS", "Seringa 10 ml", Categoria.INSUMO, "Unidade", null, "Caixa", 50));
    esvaziarMemoria();

    Produto lido = produtos.findById(gravado.getId()).orElseThrow();

    assertNotNull(lido.getId());
    assertNotNull(lido.getCriadoEm());
    assertNotNull(lido.getAtualizadoEm());
    assertEquals("T-INS", lido.getCodigoInterno());
    assertEquals(Categoria.INSUMO, lido.getCategoria());
    assertNull(lido.getConcentracao());
    assertEquals(50, lido.getEstoqueMinimo());
  }

  @Test
  void loteGravadoVoltaDoBancoComOProduto() {
    Produto produto =
        produtos.save(
            Produto.novo(
                "T-MED", "Dipirona", Categoria.MEDICAMENTO, "Comprimido", "500 mg", "Caixa", 10));
    Lote gravado =
        lotes.save(
            Lote.novo(produto, "T-L01", "Anderson Silva Farmacêutica", VALIDADE, 100, ENTRADA));
    esvaziarMemoria();

    Lote lido = lotes.findById(gravado.getId()).orElseThrow();

    assertEquals(produto.getId(), lido.getProduto().getId());
    assertEquals("Dipirona", lido.getProduto().getNome());
    assertEquals(VALIDADE, lido.getDataValidade());
    assertEquals(ENTRADA, lido.getDataEntrada());
    assertEquals(100, lido.getQuantidadeAtual());
  }

  private void esvaziarMemoria() {
    entityManager.flush();
    entityManager.clear();
  }
}
