package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Copia do endereco no momento da compra (objeto embutido no Pedido).
 * Assim o historico de compras nao muda se o cliente editar ou excluir
 * o endereco depois.
 */
@Embeddable
public class EnderecoEntrega {

    @Column(name = "entrega_logradouro")
    private String logradouro;

    @Column(name = "entrega_numero")
    private String numero;

    @Column(name = "entrega_complemento")
    private String complemento;

    @Column(name = "entrega_bairro")
    private String bairro;

    @Column(name = "entrega_cep")
    private String cep;

    @Column(name = "entrega_municipio")
    private String municipio;

    @Column(name = "entrega_uf")
    private String uf;

    public EnderecoEntrega() {
    }

    public static EnderecoEntrega fromEndereco(Endereco endereco) {
        EnderecoEntrega entrega = new EnderecoEntrega();
        entrega.setLogradouro(endereco.getLogradouro());
        entrega.setNumero(endereco.getNumero());
        entrega.setComplemento(endereco.getComplemento());
        entrega.setBairro(endereco.getBairro());
        entrega.setCep(endereco.getCep());
        entrega.setMunicipio(endereco.getMunicipio().getNome());
        entrega.setUf(endereco.getMunicipio().getEstado().getSigla());
        return entrega;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }
}
