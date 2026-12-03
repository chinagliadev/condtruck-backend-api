package com.chinaglia.condtruck.DTO.response;

import java.time.LocalDateTime;

public record ListaEntregasParadasHaMaisTempo(
	    String nome,
	    String apartamento,
	    String bloco,
	    String plataforma,
	    String status_entrega,
	    LocalDateTime chegada,
	    Long dias_passados
		) {

}
