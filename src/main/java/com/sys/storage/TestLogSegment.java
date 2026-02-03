package com.sys.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestLogSegment {
    public static void main(String[] args) throws Exception {
        Path path = Path.of("segment-0000.log");

        Files.deleteIfExists(path);

        try (LogSegment segment = new LogSegment(path)) {
            System.out.println("Segmento abierto.");

            String mensaje1 = "Primer mensaje";
            String mensaje2 = "Segundo mensaje";

            long offset1 = segment.append(ByteBuffer.wrap(mensaje1.getBytes(StandardCharsets.UTF_8)));
            System.out.println("Escrito mensaje1 en offset: " + offset1);

            long offset2 = segment.append(ByteBuffer.wrap(mensaje2.getBytes(StandardCharsets.UTF_8)));
            System.out.println("Escrito mensaje2 en offset: " + offset2);

            ByteBuffer readBuffer = segment.read(offset1, mensaje1.length());
            String leido = StandardCharsets.UTF_8.decode(readBuffer).toString();

            System.out.println("Leido de disco: " + leido);

            if (mensaje1.equals(leido)) {
                System.out.println("Leido el mensaje que se ha escrito con éxito");
            } else {
                System.out.println("ERROR: Datos corruptos");
            }
        }
    }
}
