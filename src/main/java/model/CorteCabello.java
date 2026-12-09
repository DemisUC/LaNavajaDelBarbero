package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CorteCabello extends Reserva implements SolicitarAsesoria {
    private String estilo;
    private int duracionMinutos;
    private String asesoriaSolicitada;

    public CorteCabello(String codigo, LocalDate fechaReserva, LocalTime horaInicio, Cliente cliente,
                        String estado, String estilo, int duracionMinutos, String asesoriaSolicitada) {
        super(codigo, fechaReserva, horaInicio, cliente, estado);
        this.estilo = estilo;
        this.duracionMinutos = duracionMinutos;
        this.asesoriaSolicitada = (asesoriaSolicitada == null || asesoriaSolicitada.isBlank())
                ? "Sin asesoría" : asesoriaSolicitada;
    }

    @Override
    public int calcularPrecio() {
        return (duracionMinutos / 30) * 7000;
    }

    @Override
    public String getTipoServicio() { return "CORTE"; }

    @Override
    public String getDetalleEspecifico() {
        return "Estilo: " + estilo + " | " + duracionMinutos + " min | Asesoría: " + asesoriaSolicitada;
    }

    @Override
    public void registrarAsesoria(String detalleAsesoria) { this.asesoriaSolicitada = detalleAsesoria; }

    @Override
    public String obtenerDetalleAsesoria() { return this.asesoriaSolicitada; }

    public String getEstilo() { return estilo; }
    public void setEstilo(String estilo) { this.estilo = estilo; }
    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}
