package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ArregloBarba extends Reserva implements SolicitarAsesoria {
    private String barbero;
    private int duracionMinutos;
    private String asesoriaSolicitada;

    public ArregloBarba(String codigo, LocalDate fechaReserva, LocalTime horaInicio, Cliente cliente,
                        String estado, String barbero, int duracionMinutos, String asesoriaSolicitada) {
        super(codigo, fechaReserva, horaInicio, cliente, estado);
        this.barbero = barbero;
        this.duracionMinutos = duracionMinutos;
        this.asesoriaSolicitada = (asesoriaSolicitada == null || asesoriaSolicitada.isBlank())
                ? "Sin asesoría" : asesoriaSolicitada;
    }

    @Override
    public int calcularPrecio() {
        return (duracionMinutos == 45) ? 9000 : 6000;
    }

    @Override
    public String getTipoServicio() { return "BARBA"; }

    @Override
    public String getDetalleEspecifico() {
        return "Barbero: " + barbero + " | " + duracionMinutos + " min | Asesoría: " + asesoriaSolicitada;
    }

    @Override
    public void registrarAsesoria(String detalleAsesoria) { this.asesoriaSolicitada = detalleAsesoria; }

    @Override
    public String obtenerDetalleAsesoria() { return this.asesoriaSolicitada; }

    public String getBarbero() { return barbero; }
    public void setBarbero(String barbero) { this.barbero = barbero; }
    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}
