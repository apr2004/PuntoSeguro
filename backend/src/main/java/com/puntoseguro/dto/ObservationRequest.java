package com.puntoseguro.dto;
import jakarta.validation.constraints.*; import lombok.Getter;
/** El texto y el indicio son editables. El autor y la fecha los pone la plataforma. */
@Getter public class ObservationRequest {
 @NotBlank @Size(max=2000) private String texto;
 @lombok.Setter private Boolean indicioAbandono;
 /** Se recorta al recibirlo, así la longitud máxima no cuenta los espacios del principio y del final. */
 public void setTexto(String texto) { this.texto = texto == null ? null : texto.strip(); }
}
