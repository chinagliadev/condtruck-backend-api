package com.chinaglia.condtruck.DTO.response;

import java.time.LocalDateTime;

public record UltimasMovimentacoes(
	    String nome,
	    String apartamento,
	    String bloco,
	    String cpf,
	    String statusEntrega,
	    LocalDateTime chegada,
	    String plataforma
	) {}
