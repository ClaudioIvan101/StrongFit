package com.ivan.gimnasio.persistence.entity;
import com.ivan.gimnasio.util.MetodoPago;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Cobro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal monto;
    private String detalle;
    private LocalDateTime fechaCobro;
    @ManyToOne
    @JoinColumn(name = "socio_id")
    private Socio socio;
    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago;
    @ManyToOne
    @JoinColumn(name = "membresia_id")
    private Membresia membresia;

    public Membresia getMembresia() {
        return membresia;
    }

    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFechaCobro() {
        return fechaCobro;
    }

    public void setFechaCobro(LocalDateTime fechaCobro) {
        this.fechaCobro = fechaCobro;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }
    @Override
    public String toString() {
        return "Cobro{" +
                "id=" + id +
                ", monto=" + monto +
                ", socio=" + (socio != null ? socio.getNombre() : "N/A") +
                ", fecha=" + fechaCobro +
                ", metodoPago=" + metodoPago +
                '}';
    }

}
