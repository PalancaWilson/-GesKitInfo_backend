package com.palancawilson.geskitinfo_backend.dto;

/** Pedido de verificação de chegada ao ISPTEC (sem parâmetros obrigatórios). */
public record ChegadaRequest(String local, String latitude, String longitude) {}
