package br.com.pedidoemdia;
import br.com.pedidoemdia.domain.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class PedidoTest {
    DadosPedido dados(String arte, int quantidade){return new DadosPedido("Ana","83999999999","Caneca",quantidade,arte,LocalDate.now().plusDays(3));}
    @Test void cadastroEEdicao(){Pedido p=new Pedido(dados("Azul",2));assertEquals(Situacao.RECEBIDO,p.getSituacao());p.alterarDetalhes(dados("Verde",2));assertEquals("Azul",p.getHistorico().get(0).getValorAnterior());assertEquals("Verde",p.getHistorico().get(0).getValorNovo());}
    @Test void quantidadeInvalida(){assertThrows(IllegalArgumentException.class,()->new Pedido(dados("Azul",0)));}
    @Test void fluxo(){Pedido p=new Pedido(dados("Azul",2));assertThrows(IllegalStateException.class,()->p.avancarSituacao(Situacao.PRONTO));p.avancarSituacao(Situacao.EM_PRODUCAO);assertThrows(IllegalStateException.class,()->p.alterarDetalhes(dados("Verde",2)));p.avancarSituacao(Situacao.PRONTO);p.avancarSituacao(Situacao.ENTREGUE);assertThrows(IllegalStateException.class,()->p.avancarSituacao(Situacao.RECEBIDO));assertEquals(3,p.getHistorico().size());}
}
