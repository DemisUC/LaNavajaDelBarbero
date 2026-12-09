package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CuidadoFacial extends Reserva implements RegistrarProductos {
    private String tipoFacial;
    private boolean incluyeMasaje;
    private String productosRegistrados;

    public CuidadoFacial(String codigo, LocalDate fechaReserva, LocalTime horaInicio, Cliente cliente,
                         String estado, String tipoFacial, boolean incluyeMasaje, String productosRegistrados) {
        super(codigo, fechaReserva, horaInicio, cliente, estado);
        this.tipoFacial = tipoFacial;
        this.incluyeMasaje = incluyeMasaje;
        this.productosRegistrados = (productosRegistrados == null || productosRegistrados.isBlank())
                ? "Sin productos" : productosRegistrados;
    }

    @Override
    public int calcularPrecio() {
        return incluyeMasaje ? 14000 : 10000;
    }

    @Override
    public String getTipoServicio() { return "FACIAL"; }

    @Override
    public String getDetalleEspecifico() {
        String masajeTxt = incluyeMasaje ? "Con masaje" : "Sin masaje";
        return "Servicio: " + tipoFacial + " | " + masajeTxt + " | Prod: " + productosRegistrados;
    }

    @Override
    public void registrarProductosUtilizados(String productos) { this.productosRegistrados = productos; }

    @Override
    public String obtenerProductosUtilizados() { return this.productosRegistrados; }

    public String getTipoFacial() { return tipoFacial; }
    public void setTipoFacial(String tipoFacial) { this.tipoFacial = tipoFacial; }
    public boolean isIncluyeMasaje() { return incluyeMasaje; }
    public void setIncluyeMasaje(boolean incluyeMasaje) { this.incluyeMasaje = incluyeMasaje; }
}
