package com.cloud.ms_consumidor.service;

import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class JsonFileConsumer {

    private final Logger log = LoggerFactory.getLogger(JsonFileConsumer.class);
    
    // Carperta para reportes de horarios
    private static final String CARPETA_SALIDA = "reportes_horarios";

    // Escucha la cola de HORARIOS con ACK Manual
    @RabbitListener(queues = "cola-horarios", ackMode = "MANUAL")
    public void generarReporte(String mensajeJson, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        log.info(">>> [HORARIO] Recibido: {}", mensajeJson);

        try {
            // 1. Crear directorio
            File directorio = new File(CARPETA_SALIDA);
            if (!directorio.exists()) directorio.mkdirs();

            // 2. Escribir archivo
            String nombreArchivo = "horario_" + System.currentTimeMillis() + ".json";
            Path ruta = Paths.get(CARPETA_SALIDA, nombreArchivo);
            Files.write(ruta, mensajeJson.getBytes());
            
            log.info(">>> [ARCHIVO] Generado: {}", nombreArchivo);

            // 3. Confirmar a Rabbit (ACK)
            channel.basicAck(tag, false);

        } catch (IOException e) {
            log.error(">>> [ERROR] Falló escritura. Reintentando...");
            try {
                // Si falla se realiza NACK para reintentar luego
                channel.basicNack(tag, false, true); 
            } catch (IOException ex) { ex.printStackTrace(); }
        }
    }
}