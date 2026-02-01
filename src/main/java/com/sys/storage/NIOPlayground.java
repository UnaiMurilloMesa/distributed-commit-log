package com.sys.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class NIOPlayground {
    public static void main(String[] args) {
        String fileName = "dcl-test.log";
        String content = "Hola beibi";

        // Escritura
        try (FileChannel writeChannel = FileChannel.open(
                Path.of(fileName),
                StandardOpenOption.CREATE, // Crear si no existe
                StandardOpenOption.WRITE, // Permiso de escritura
                StandardOpenOption.TRUNCATE_EXISTING // Borrar contenido previo para este test
        )) {
            // Conviertes el string a bytes
            byte[] rawBytes = content.getBytes(StandardCharsets.UTF_8);

            // Asignamos un ByteBuffer del tamaño necesario
            ByteBuffer buffer = ByteBuffer.allocate(rawBytes.length);

            // Ponemos los bytes en el buffer (ya que el buffer está en modo escritura)
            buffer.put(rawBytes);

            // Cambiamos de modo escritura a lectura para que el canal lo lea
            buffer.flip();

            // Escribimos el contenido del buffer al canal (por disco vaya)
            writeChannel.write(buffer);

            System.out.println("Escritura realizada con éxito: " + content);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Lectura
        try (FileChannel readChannel = FileChannel.open(
                Path.of(fileName),
                StandardOpenOption.READ
        )) {
            // Asignamos un buffer, que de momento será de 1024 bytes pq no se de que tamaño tendrá que ser
            ByteBuffer buffer = ByteBuffer.allocate(1024);

            // Leemos del canal hacia el buffer
            int bytesRead = readChannel.read(buffer);

            if (bytesRead != -1) {
                // Flipeamos de nuevo para leer del buffer y así imprimir
                buffer.flip();

                // Convertimos los bytes del buffer a String
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);

                String readContent = new String(data, StandardCharsets.UTF_8);
                System.out.println("Lectura realizada con éxito: " + readContent);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
