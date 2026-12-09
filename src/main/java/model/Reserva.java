package model;

import dao.ValidacionException;
import java.time.LocalDate;
import java.time.LocalTime;

public abstract class Reserva {
    private String codigo;
    private LocalDate fechaReserva;
    private LocalTime horaInicio;
    private Cliente cliente;
    private String estado; // Pendiente, Confirmada, En curso, Finalizada

    public Reserva(String codigo, LocalDate fechaReserva, LocalTime horaInicio, Cliente cliente, String estado) {
        this.codigo = codigo;
        this.fechaReserva = fechaReserva;
        this.horaInicio = horaInicio;
        this.cliente = cliente;
        this.estado = (estado == null || estado.isBlank()) ? "Pendiente" : estado;
    }

    public abstract int calcularPrecio();
    public abstract String getTipoServicio();
    public abstract String getDetalleEspecifico();

    public void avanzarEstado() throws ValidacionException {
        switch (this.estado) {
            case "Pendiente" -> this.estado = "Confirmada";
            case "Confirmada" -> this.estado = "En curso";
            case "En curso" -> this.estado = "Finalizada";
            case "Finalizada" -> throw new ValidacionException("La reserva ya se encuentra Finalizada y no puede avanzar más.");
            default -> throw new ValidacionException("Estado actual desconocido: " + this.estado);
        }
    }

    public void avanzarEstado(String nuevoEstado) throws ValidacionException {
        if (this.estado.equals("Pendiente") && nuevoEstado.equals("Confirmada")) {
            this.estado = nuevoEstado;
        } else if (this.estado.equals("Confirmada") && nuevoEstado.equals("En curso")) {
            this.estado = nuevoEstado;
        } else if (this.estado.equals("En curso") && nuevoEstado.equals("Finalizada")) {
            this.estado = nuevoEstado;
        } else {
            throw new ValidacionException("Transición de estado inválida: de '" + this.estado + "' a '" + nuevoEstado + "'.");
        }
    }

    public boolean estaActiva() {
        return !"Finalizada".equalsIgnoreCase(this.estado);
    }

    public String getCodigo() { return codigo; }
    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}