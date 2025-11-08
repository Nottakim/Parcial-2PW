package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "parqueaderos")
public class Parqueadero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Placa del vehículo: alfanumérico, máximo 6 caracteres
    @Column(length = 6, nullable = false)
    @Size(max = 6)
    private String placa;

    // Hora de entrada: campo numérico que representa la hora de ingreso
    @Column(name = "hora_entrada")
    private Integer horaEntrada;

    // Hora de salida: campo numérico editable solo cuando el vehículo salga
    @Column(name = "hora_salida")
    private Integer horaSalida;

    // Ubicación: campo alfanumérico (por ejemplo A-2, B-41, CS-875)
    @Column(length = 20)
    private String ubicacion;

    // Tipo de vehículo: referencia a tabla independiente
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_vehiculo_id")
    private TipoVehiculo tipoVehiculo;

    public Parqueadero() {}

    public Parqueadero(String placa, Integer horaEntrada, Integer horaSalida, String ubicacion, TipoVehiculo tipoVehiculo) {
        this.placa = placa;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.ubicacion = ubicacion;
        this.tipoVehiculo = tipoVehiculo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public Integer getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(Integer horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public Integer getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(Integer horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }
}