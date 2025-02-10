/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package Beans;

/**
 *
 * @author LuisSulu
 */
public class OtroPago {
    private String TipoOtroPago;
    private String Clave;
    private String Concepto;
    private String Importe;
    private String SubsidioCausado;
    private String SaldoAFavor;
    private String Ano;
    private String RemanenteSalFav;

    public void setTipoOtroPago(String TipoOtroPago) {
        this.TipoOtroPago = TipoOtroPago;
    }

    public void setClave(String Clave) {
        this.Clave = Clave;
    }

    public void setConcepto(String Concepto) {
        this.Concepto = Concepto;
    }

    public void setImporte(String Importe) {
        this.Importe = Importe;
    }

    public void setSubsidioCausado(String SubsidioCausado) {
        this.SubsidioCausado = SubsidioCausado;
    }

    public void setSaldoAFavor(String SaldoAFavor) {
        this.SaldoAFavor = SaldoAFavor;
    }

    public void setAno(String Ano) {
        this.Ano = Ano;
    }

    public void setRemanenteSalFav(String RemanenteSalFav) {
        this.RemanenteSalFav = RemanenteSalFav;
    }

    public String getTipoOtroPago() {
        return TipoOtroPago;
    }

    public String getClave() {
        return Clave;
    }

    public String getConcepto() {
        return Concepto;
    }

    public String getImporte() {
        return Importe;
    }

    public String getSubsidioCausado() {
        return SubsidioCausado;
    }

    public String getSaldoAFavor() {
        return SaldoAFavor;
    }

    public String getAno() {
        return Ano;
    }

    public String getRemanenteSalFav() {
        return RemanenteSalFav;
    }
    
}
